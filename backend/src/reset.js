const { randomInt, createHmac, randomBytes, timingSafeEqual } = require('node:crypto');

function makeCodes(now = Date.now) {
  const key = randomBytes(32);
  const digest = (email, pin) => createHmac('sha256', key).update(email + ':' + pin).digest();
  const codes = new Map();
  const limits = new Map();
  const ttl = 300000;
  function allow(id, max, interval) {
    const time = now();
    for (const [k, v] of limits) if (v.until <= time) limits.delete(k);
    if (!limits.has(id)) limits.set(id, { count: 0, until: time + interval });
    return ++limits.get(id).count <= max;
  }
  function issue(email, user) {
    for (const [k, v] of codes) if (v.until <= now()) codes.delete(k);
    const pin = String(randomInt(1000000)).padStart(6, '0');
    codes.set(email, { hash: digest(email, pin), until: now() + ttl, left: 5,
      id: user.id, passwordHash: user.passwordHash });
    return pin;
  }
  function consume(email, pin) {
    const item = codes.get(email);
    if (!item || now() >= item.until) {
      codes.delete(email);
      return null;
    }
    const match = timingSafeEqual(item.hash, digest(email, pin));
    if (match || --item.left === 0) codes.delete(email);
    return match ? item : null;
  }
  return { allow, issue, consume };
}

function install(router, { prisma, bcrypt, z, asyncHandler, validate, ApiError }) {
  const store = makeCodes();
  const env = process.env;
  const demo = env.HOST === '127.0.0.1' && env.NODE_ENV !== 'production' && !env.SMTP_HOST;
  let mail;
  if (env.SMTP_HOST && env.SMTP_USER && env.SMTP_PASS) {
    const port = Number(env.SMTP_PORT || 465);
    mail = require('nodemailer').createTransport({
      host: env.SMTP_HOST, port, secure: port === 465, requireTLS: true,
      auth: { user: env.SMTP_USER, pass: env.SMTP_PASS }
    });
  }
  const request = z.object({ email: z.string().trim().toLowerCase().max(254).email() });
  const confirm = request.extend({
    code: z.string().regex(/^[0-9]{6}$/),
    password: z.string().min(6).max(72).refine(v => v.trim().length >= 6 && Buffer.byteLength(v) <= 72)
  });
  router.post('/forgot-password', validate(request), asyncHandler(async (req, res) => {
    if (!demo && !mail) throw new ApiError(503, 'Chưa cấu hình kênh nhận mã.');
    const { email } = req.body;
    if (!store.allow('ip:' + req.ip, 30, 300000) || !store.allow('send:' + email, 1, 60000)
        || !store.allow('hour:' + email, 6, 3600000))
      throw new ApiError(429, 'Đã giới hạn gửi mã. Vui lòng thử lại sau.');
    const user = await prisma.user.findUnique({ where: { email } });
    if (user) {
      const pin = store.issue(email, user);
      if (demo) console.log('[DEMO] OTP ' + email + ' = ' + pin + ' (5 phut)');
      else mail.sendMail({ from: env.SMTP_FROM || env.SMTP_USER, to: user.email,
        subject: 'BadmintonShop • Đặt lại mật khẩu',
        text: 'Mã xác nhận của bạn là ' + pin + '. Mã có hiệu lực 5 phút. Không chia sẻ mã này.'
      }).catch(() => console.error('Không gửi được thư khôi phục. Kiểm tra SMTP.'));
    }
    res.json({ channel: demo ? 'console' : 'email' });
  }));
  router.post('/reset-password', validate(confirm), asyncHandler(async (req, res) => {
    const { email, code, password } = req.body;
    if (!store.allow('verify:' + req.ip, 60, 300000))
      throw new ApiError(429, 'Vui lòng thử lại sau.');
    const item = store.consume(email, code);
    if (!item) throw new ApiError(400, 'Mã sai hoặc hết hạn. Sau 5 lần sai, hãy yêu cầu mã mới.');
    const result = await prisma.user.updateMany({
      where: { id: item.id, email, passwordHash: item.passwordHash },
      data: { passwordHash: await bcrypt.hash(password, 10) }
    });
    if (result.count !== 1) throw new ApiError(400, 'Vui lòng yêu cầu mã mới.');
    res.json({ ok: true });
  }));
}
module.exports = install;
module.exports.makeCodes = makeCodes;
