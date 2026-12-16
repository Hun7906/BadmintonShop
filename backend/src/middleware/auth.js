const jwt = require('jsonwebtoken');
const prisma = require('../prisma');
const { ApiError } = require('./errors');

const JWT_SECRET = process.env.JWT_SECRET || 'dev-secret-change-me';
const JWT_EXPIRES_IN = process.env.JWT_EXPIRES_IN || '7d';

function passwordVersion(user) {
  return require('node:crypto').createHmac('sha256', JWT_SECRET).update(user.passwordHash).digest('hex');
}

function signToken(user) {
  return jwt.sign({ sub: user.id, role: user.role, pv: passwordVersion(user) }, JWT_SECRET, { expiresIn: JWT_EXPIRES_IN });
}

async function resolveUser(req) {
  const header = req.headers.authorization || '';
  const [scheme, token] = header.split(' ');
  if (scheme !== 'Bearer' || !token) return null;
  try {
    const payload = jwt.verify(token, JWT_SECRET);
    const user = await prisma.user.findUnique({ where: { id: payload.sub } });
    return user && payload.pv === passwordVersion(user) ? user : null;
  } catch {
    return null;
  }
}

/** Attach req.user if a valid token is present (guest allowed). */
const optionalAuth = async (req, res, next) => {
  try {
    req.user = await resolveUser(req);
    next();
  } catch (e) {
    next(e);
  }
};

/** Require a logged-in user. */
const requireAuth = async (req, res, next) => {
  try {
    req.user = await resolveUser(req);
    if (!req.user) return next(new ApiError(401, 'Bạn cần đăng nhập (token không hợp lệ hoặc đã hết hạn)'));
    next();
  } catch (e) {
    next(e);
  }
};

/** Require ADMIN role (use after requireAuth). */
const requireAdmin = (req, res, next) => {
  if (!req.user || req.user.role !== 'ADMIN') {
    return next(new ApiError(403, 'Chỉ quản trị viên (ADMIN) mới có quyền thực hiện thao tác này'));
  }
  next();
};

module.exports = { signToken, optionalAuth, requireAuth, requireAdmin };
