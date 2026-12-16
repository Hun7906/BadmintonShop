const express = require('express');
const bcrypt = require('bcryptjs');
const { z } = require('zod');
const prisma = require('../prisma');
const { asyncHandler, validate, ApiError } = require('../middleware/errors');
const { signToken, requireAuth } = require('../middleware/auth');
const { serializeUser } = require('../utils/serializers');

const router = express.Router();
require('../reset')(router, { prisma, bcrypt, z, asyncHandler, validate, ApiError });

const registerSchema = z.object({
  name: z.string().trim().min(1, 'Tên không được để trống').max(100),
  email: z.string().trim().toLowerCase().email('Email không hợp lệ'),
  password: z.string().min(6, 'Mật khẩu tối thiểu 6 ký tự').max(100),
  phone: z.string().trim().max(20).optional(),
  address: z.string().trim().max(255).optional(),
});

const loginSchema = z.object({
  email: z.string().trim().toLowerCase().email('Email không hợp lệ'),
  password: z.string().min(1, 'Vui lòng nhập mật khẩu'),
});

const updateMeSchema = z.object({
  name: z.string().trim().min(1).max(100).optional(),
  phone: z.string().trim().max(20).nullable().optional(),
  address: z.string().trim().max(255).nullable().optional(),
});

// POST /api/v1/auth/register  -> { token, user }
router.post('/register', validate(registerSchema), asyncHandler(async (req, res) => {
  const { name, email, password, phone, address } = req.body;
  const exists = await prisma.user.findUnique({ where: { email } });
  if (exists) throw new ApiError(409, 'Email này đã được đăng ký');

  const user = await prisma.user.create({
    data: {
      name, email, phone, address,
      passwordHash: await bcrypt.hash(password, 10),
      role: 'CUSTOMER',
      notifications: {
        create: {
          title: '🎉 Chúc mừng bạn đã đăng ký tài khoản thành công!',
          message: 'Bắt đầu khám phá hàng ngàn sản phẩm vợt, giày và dịch vụ đan cước uy tín ngay hôm nay.',
          type: 'SYSTEM',
        },
      },
    },
  });
  const token = signToken(user);
  res.status(201).json({ token, user: serializeUser(user, token) });
}));

// POST /api/v1/auth/login  -> { token, user }
router.post('/login', validate(loginSchema), asyncHandler(async (req, res) => {
  const { email, password } = req.body;
  const user = await prisma.user.findUnique({ where: { email } });
  if (!user || !(await bcrypt.compare(password, user.passwordHash))) {
    throw new ApiError(401, 'Email hoặc mật khẩu không đúng');
  }
  const token = signToken(user);
  res.json({ token, user: serializeUser(user, token) });
}));

// GET /api/v1/auth/me  -> User
router.get('/me', requireAuth, (req, res) => {
  res.json(serializeUser(req.user));
});

// PUT /api/v1/auth/me  -> User
router.put('/me', requireAuth, validate(updateMeSchema), asyncHandler(async (req, res) => {
  const user = await prisma.user.update({ where: { id: req.user.id }, data: req.body });
  res.json(serializeUser(user));
}));

module.exports = router;
