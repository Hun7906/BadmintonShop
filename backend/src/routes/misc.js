const express = require('express');
const { z } = require('zod');
const prisma = require('../prisma');
const { asyncHandler, validate, ApiError } = require('../middleware/errors');
const { optionalAuth, requireAuth, requireAdmin } = require('../middleware/auth');
const { formatDateTime } = require('../utils/serializers');

// ========================= reviews =========================
// mounted at /api/v1/products/:productId/reviews
const reviews = express.Router({ mergeParams: true });

const reviewSchema = z.object({
  rating: z.coerce.number().min(1).max(5),
  comment: z.string().trim().min(1).max(1000),
  stringUsed: z.string().trim().max(200).nullish(),
});

reviews.get('/', asyncHandler(async (req, res) => {
  const rows = await prisma.review.findMany({
    where: { productId: req.params.productId },
    include: { user: { select: { name: true } } },
    orderBy: { createdAt: 'desc' },
  });
  // shape == Kotlin `Review(id, authorName, rating, comment, date, stringUsed?, userId?)`
  res.json(rows.map((r) => ({
    id: r.id,
    userId: r.userId,
    authorName: r.user.name,
    rating: r.rating,
    comment: r.comment,
    date: formatDateTime(r.createdAt),
    stringUsed: r.stringUsed ?? null,
  })));
}));

reviews.post('/', requireAuth, validate(reviewSchema), asyncHandler(async (req, res) => {
  const { productId } = req.params;
  const product = await prisma.product.findUnique({ where: { id: productId } });
  if (!product || !product.isActive) throw new ApiError(404, 'Không tìm thấy sản phẩm');

  const review = await prisma.$transaction(async (tx) => {
    const created = await tx.review.create({
      data: {
        rating: req.body.rating,
        comment: req.body.comment,
        stringUsed: req.body.stringUsed || null,
        productId,
        userId: req.user.id,
      },
    });
    const agg = await tx.review.aggregate({ where: { productId }, _avg: { rating: true }, _count: true });
    await tx.product.update({
      where: { id: productId },
      data: {
        rating: Math.round((agg._avg.rating || 5) * 10) / 10,
        reviewCount: Math.max(agg._count, product.reviewCount + 1),
      },
    });
    return created;
  });
  res.status(201).json({
    id: review.id,
    userId: req.user.id,
    authorName: req.user.name,
    rating: review.rating,
    comment: review.comment,
    date: formatDateTime(review.createdAt),
    stringUsed: review.stringUsed ?? null,
  });
}));

reviews.delete('/:reviewId', requireAuth, asyncHandler(async (req, res) => {
  const { productId, reviewId } = req.params;
  const existing = await prisma.review.findUnique({ where: { id: reviewId } });
  if (!existing || existing.productId !== productId) {
    throw new ApiError(404, 'Không tìm thấy đánh giá');
  }
  if (existing.userId !== req.user.id && req.user.role !== 'ADMIN') {
    throw new ApiError(403, 'Bạn chỉ có thể xóa đánh giá của chính mình');
  }

  await prisma.$transaction(async (tx) => {
    await tx.review.delete({ where: { id: reviewId } });
    const product = await tx.product.findUnique({ where: { id: productId } });
    if (product) {
      const agg = await tx.review.aggregate({ where: { productId }, _avg: { rating: true }, _count: true });
      await tx.product.update({
        where: { id: productId },
        data: {
          rating: agg._count > 0 ? Math.round((agg._avg.rating || 5) * 10) / 10 : 5.0,
          reviewCount: Math.max(0, product.reviewCount - 1),
        },
      });
    }
  });
  res.status(204).end();
}));

// ========================= sync =========================
// GET /api/v1/sync/state -> cheap "version" strings. The app polls this every few seconds
// and only re-downloads a list when its version changed  => near-realtime sync admin <-> customer.
const sync = express.Router();

const version = (agg) => `${agg._count}|${agg._max.updatedAt ? new Date(agg._max.updatedAt).getTime() : 0}`;

sync.get('/state', optionalAuth, asyncHandler(async (req, res) => {
  const products = await prisma.product.aggregate({ _count: true, _max: { updatedAt: true } });
  const state = { products: version(products), orders: null, notifications: null, wishlist: null };

  if (req.user) {
    const orderWhere = req.user.role === 'ADMIN' ? {} : { userId: req.user.id };
    const orders = await prisma.order.aggregate({ where: orderWhere, _count: true, _max: { updatedAt: true } });
    state.orders = version(orders);

    const notif = await prisma.notification.aggregate({ where: { userId: req.user.id }, _count: true, _max: { createdAt: true } });
    const unread = await prisma.notification.count({ where: { userId: req.user.id, isRead: false } });
    state.notifications = `${notif._count}|${unread}|${notif._max.createdAt ? new Date(notif._max.createdAt).getTime() : 0}`;

    const fav = await prisma.favorite.aggregate({ where: { userId: req.user.id }, _count: true, _max: { createdAt: true } });
    state.wishlist = `${fav._count}|${fav._max.createdAt ? new Date(fav._max.createdAt).getTime() : 0}`;
  }
  res.json(state);
}));

// ========================= admin stats =========================
const admin = express.Router();
admin.use(requireAuth, requireAdmin);

// GET /api/v1/admin/stats
admin.get('/stats', asyncHandler(async (req, res) => {
  const [revenue, byStatus, productCount, lowStock, customerCount] = await Promise.all([
    prisma.order.aggregate({ where: { status: { not: 'CANCELLED' } }, _sum: { totalAmount: true } }),
    prisma.order.groupBy({ by: ['status'], _count: true }),
    prisma.product.count({ where: { isActive: true } }),
    prisma.product.findMany({
      where: { isActive: true, stockQuantity: { lte: 5 } },
      select: { id: true, name: true, stockQuantity: true },
      orderBy: { stockQuantity: 'asc' },
    }),
    prisma.user.count({ where: { role: 'CUSTOMER' } }),
  ]);
  res.json({
    totalRevenue: revenue._sum.totalAmount || 0,
    ordersByStatus: Object.fromEntries(byStatus.map((s) => [s.status, s._count])),
    productCount,
    customerCount,
    lowStockProducts: lowStock,
  });
}));

// GET /api/v1/admin/users
admin.get('/users', asyncHandler(async (req, res) => {
  const users = await prisma.user.findMany({
    select: { id: true, name: true, email: true, role: true, phone: true, createdAt: true, _count: { select: { orders: true } } },
    orderBy: { createdAt: 'desc' },
  });
  res.json(users);
}));

module.exports = { reviews, sync, admin };
