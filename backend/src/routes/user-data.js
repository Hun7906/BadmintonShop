const express = require('express');
const prisma = require('../prisma');
const { asyncHandler, ApiError } = require('../middleware/errors');
const { requireAuth } = require('../middleware/auth');
const { serializeNotification } = require('../utils/serializers');

// ======================= /api/v1/wishlist =======================
const wishlist = express.Router();
wishlist.use(requireAuth);

async function favoriteIds(userId) {
  const rows = await prisma.favorite.findMany({
    where: { userId, product: { isActive: true } },
    orderBy: { createdAt: 'desc' },
  });
  return rows.map((r) => r.productId);
}

// GET /api/v1/wishlist -> ["p1","p2"]
wishlist.get('/', asyncHandler(async (req, res) => {
  res.json(await favoriteIds(req.user.id));
}));

// POST /api/v1/wishlist/:productId/toggle -> { favorite: bool, productIds: [...] }
wishlist.post('/:productId/toggle', asyncHandler(async (req, res) => {
  const { productId } = req.params;
  const product = await prisma.product.findUnique({ where: { id: productId } });
  if (!product || !product.isActive) throw new ApiError(404, 'Không tìm thấy sản phẩm');

  const key = { userId_productId: { userId: req.user.id, productId } };
  const existing = await prisma.favorite.findUnique({ where: key });
  if (existing) await prisma.favorite.delete({ where: key });
  else await prisma.favorite.create({ data: { userId: req.user.id, productId } });

  res.json({ favorite: !existing, productIds: await favoriteIds(req.user.id) });
}));

// ===================== /api/v1/notifications =====================
const notifications = express.Router();
notifications.use(requireAuth);

const listFor = async (userId) => (await prisma.notification.findMany({
  where: { userId }, orderBy: { createdAt: 'desc' }, take: 100,
})).map(serializeNotification);

// GET /api/v1/notifications -> AppNotification[]
notifications.get('/', asyncHandler(async (req, res) => {
  res.json(await listFor(req.user.id));
}));

// PUT /api/v1/notifications/read-all
notifications.put('/read-all', asyncHandler(async (req, res) => {
  await prisma.notification.updateMany({ where: { userId: req.user.id, isRead: false }, data: { isRead: true } });
  res.json(await listFor(req.user.id));
}));

// PUT /api/v1/notifications/:id/read
notifications.put('/:id/read', asyncHandler(async (req, res) => {
  await prisma.notification.updateMany({ where: { id: req.params.id, userId: req.user.id }, data: { isRead: true } });
  res.json(await listFor(req.user.id));
}));

// DELETE /api/v1/notifications/read  -> delete all read notifications
notifications.delete('/read', asyncHandler(async (req, res) => {
  await prisma.notification.deleteMany({ where: { userId: req.user.id, isRead: true } });
  res.json(await listFor(req.user.id));
}));

// DELETE /api/v1/notifications/:id
notifications.delete('/:id', asyncHandler(async (req, res) => {
  await prisma.notification.deleteMany({ where: { id: req.params.id, userId: req.user.id } });
  res.json(await listFor(req.user.id));
}));

module.exports = { wishlist, notifications };
