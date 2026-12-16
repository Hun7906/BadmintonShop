const express = require('express');
const { z } = require('zod');
const prisma = require('../prisma');
const { asyncHandler, validate, ApiError } = require('../middleware/errors');
const { requireAuth, requireAdmin } = require('../middleware/auth');
const { serializeOrder, ORDER_INCLUDE } = require('../utils/serializers');
const {
  PAYMENT_METHODS, ORDER_STATUSES, ORDER_STATUS_LABELS, ORDER_TRANSITIONS,
} = require('../constants');

const router = express.Router();
router.use(requireAuth);

const itemSchema = z.object({
  productId: z.string().min(1),
  quantity: z.coerce.number().int().min(1, 'Số lượng tối thiểu 1').max(99),
  stringProductId: z.string().min(1).nullish(),
  stringTensionLbs: z.coerce.number().int().min(15).max(35).nullish(),
  selectedSize: z.string().trim().max(10).nullish(),
});

const createOrderSchema = z.object({
  customerName: z.string().trim().min(1, 'Vui lòng nhập tên người nhận').max(100),
  customerPhone: z.string().trim().regex(/^[0-9+\s.-]{8,15}$/, 'Số điện thoại không hợp lệ'),
  customerAddress: z.string().trim().min(5, 'Địa chỉ quá ngắn').max(255),
  paymentMethod: z.enum(PAYMENT_METHODS).default('CASH'),
  note: z.string().trim().max(500).nullish(),
  items: z.array(itemSchema).min(1, 'Giỏ hàng trống'),
});

const statusSchema = z.object({ status: z.enum(ORDER_STATUSES) });
const cancelSchema = z.object({ reason: z.string().trim().max(300).optional() });

async function generateOrderId(tx) {
  for (let i = 0; i < 10; i += 1) {
    const id = `ORD-${Math.floor(100000 + Math.random() * 900000)}`;
    // eslint-disable-next-line no-await-in-loop
    if (!(await tx.order.findUnique({ where: { id } }))) return id;
  }
  return `ORD-${Date.now()}`;
}

/** Return stock of every product/string in the order (used when cancelling). */
async function restoreStock(tx, order) {
  for (const item of order.items) {
    // eslint-disable-next-line no-await-in-loop
    await tx.product.update({ where: { id: item.productId }, data: { stockQuantity: { increment: item.quantity } } });
    if (item.stringProductId) {
      // eslint-disable-next-line no-await-in-loop
      await tx.product.update({ where: { id: item.stringProductId }, data: { stockQuantity: { increment: item.quantity } } });
    }
  }
}

// GET /api/v1/orders  -> customer: own orders, admin: all orders (?status=)
router.get('/', asyncHandler(async (req, res) => {
  const where = req.user.role === 'ADMIN' ? {} : { userId: req.user.id };
  if (req.query.status && ORDER_STATUSES.includes(req.query.status)) where.status = req.query.status;
  const orders = await prisma.order.findMany({ where, include: ORDER_INCLUDE, orderBy: { createdAt: 'desc' } });
  res.json(orders.map(serializeOrder));
}));

// GET /api/v1/orders/:id
router.get('/:id', asyncHandler(async (req, res) => {
  const order = await prisma.order.findUnique({ where: { id: req.params.id }, include: ORDER_INCLUDE });
  if (!order || (req.user.role !== 'ADMIN' && order.userId !== req.user.id)) {
    throw new ApiError(404, 'Không tìm thấy đơn hàng');
  }
  res.json(serializeOrder(order));
}));

// POST /api/v1/orders  -> place order. Prices are taken from DB (never trust client), stock is decremented atomically.
router.post('/', validate(createOrderSchema), asyncHandler(async (req, res) => {
  const body = req.body;

  const order = await prisma.$transaction(async (tx) => {
    const ids = [...new Set(body.items.flatMap((i) => [i.productId, i.stringProductId].filter(Boolean)))];
    const products = await tx.product.findMany({ where: { id: { in: ids } } });
    const byId = new Map(products.map((p) => [p.id, p]));

    // total quantity needed per product (a racket strung with a string consumes 1 string per racket)
    const needed = new Map();
    const lines = body.items.map((item) => {
      const product = byId.get(item.productId);
      if (!product || !product.isActive) throw new ApiError(400, `Sản phẩm ${item.productId} không tồn tại hoặc đã ngừng bán`);
      let stringProduct = null;
      if (item.stringProductId) {
        stringProduct = byId.get(item.stringProductId);
        if (!stringProduct || !stringProduct.isActive || stringProduct.category !== 'STRING') {
          throw new ApiError(400, `Cước đan ${item.stringProductId} không hợp lệ`);
        }
        needed.set(stringProduct.id, (needed.get(stringProduct.id) || 0) + item.quantity);
      }
      needed.set(product.id, (needed.get(product.id) || 0) + item.quantity);

      const stringPrice = stringProduct ? stringProduct.price : 0;
      return {
        productId: product.id,
        productName: product.name,
        unitPrice: product.price,
        quantity: item.quantity,
        stringProductId: stringProduct?.id ?? null,
        stringName: stringProduct?.name ?? null,
        stringPrice,
        stringTensionLbs: stringProduct ? (item.stringTensionLbs ?? null) : null,
        selectedSize: item.selectedSize ?? null,
        lineTotal: (product.price + stringPrice) * item.quantity,
      };
    });

    // atomic stock decrement: only succeeds if enough stock is left
    for (const [productId, qty] of needed) {
      // eslint-disable-next-line no-await-in-loop
      const result = await tx.product.updateMany({
        where: { id: productId, stockQuantity: { gte: qty } },
        data: { stockQuantity: { decrement: qty } },
      });
      if (result.count === 0) {
        const p = byId.get(productId);
        throw new ApiError(409, `"${p.name}" chỉ còn ${p.stockQuantity} sản phẩm trong kho`);
      }
    }

    const id = await generateOrderId(tx);
    const totalAmount = lines.reduce((sum, l) => sum + l.lineTotal, 0);

    const created = await tx.order.create({
      data: {
        id,
        userId: req.user.id,
        customerName: body.customerName,
        customerPhone: body.customerPhone,
        customerAddress: body.customerAddress,
        paymentMethod: body.paymentMethod,
        note: body.note || null,
        totalAmount,
        status: 'PREPARING',
        items: { create: lines },
      },
      include: ORDER_INCLUDE,
    });

    await tx.notification.create({
      data: {
        userId: req.user.id,
        title: '🛍️ Đặt hàng thành công',
        message: `Đơn hàng #${id} đã được tiếp nhận. Shop đang chuẩn bị hàng cho bạn.`,
        type: 'ORDER_STATUS',
        relatedOrderId: id,
      },
    });
    return created;
  });

  res.status(201).json(serializeOrder(order));
}));

// POST /api/v1/orders/:id/cancel  -> customer cancels own order (only while PREPARING)
router.post('/:id/cancel', validate(cancelSchema), asyncHandler(async (req, res) => {
  const updated = await prisma.$transaction(async (tx) => {
    const order = await tx.order.findUnique({ where: { id: req.params.id }, include: { items: true } });
    if (!order || (req.user.role !== 'ADMIN' && order.userId !== req.user.id)) {
      throw new ApiError(404, 'Không tìm thấy đơn hàng');
    }
    if (order.status !== 'PREPARING') {
      throw new ApiError(409, `Không thể hủy đơn ở trạng thái "${ORDER_STATUS_LABELS[order.status]}"`);
    }
    await restoreStock(tx, order);
    const result = await tx.order.update({
      where: { id: order.id },
      data: { status: 'CANCELLED', cancelReason: req.body.reason || null },
      include: ORDER_INCLUDE,
    });
    if (order.userId) {
      await tx.notification.create({
        data: {
          userId: order.userId,
          title: `🔄 Đã hủy đơn #${order.id}`,
          message: `Yêu cầu hủy đơn & hoàn tiền đã được ghi nhận.${req.body.reason ? ` Lý do: ${req.body.reason}` : ''}`,
          type: 'ORDER_STATUS',
          relatedOrderId: order.id,
        },
      });
    }
    return result;
  });
  res.json(serializeOrder(updated));
}));

// PUT /api/v1/orders/:id/status?status=SHIPPING   (ADMIN)   - status may also be sent in JSON body
router.put('/:id/status', requireAdmin, asyncHandler(async (req, res) => {
  const parsed = statusSchema.safeParse({ status: req.query.status ?? req.body?.status });
  if (!parsed.success) throw new ApiError(400, `Trạng thái không hợp lệ. Cho phép: ${ORDER_STATUSES.join(', ')}`);
  const { status } = parsed.data;

  const updated = await prisma.$transaction(async (tx) => {
    const order = await tx.order.findUnique({ where: { id: req.params.id }, include: { items: true } });
    if (!order) throw new ApiError(404, 'Không tìm thấy đơn hàng');
    if (order.status === status) return tx.order.findUnique({ where: { id: order.id }, include: ORDER_INCLUDE });
    if (!ORDER_TRANSITIONS[order.status].includes(status)) {
      throw new ApiError(409, `Không thể chuyển đơn từ "${ORDER_STATUS_LABELS[order.status]}" sang "${ORDER_STATUS_LABELS[status]}"`);
    }
    if (status === 'CANCELLED') await restoreStock(tx, order);

    const result = await tx.order.update({ where: { id: order.id }, data: { status }, include: ORDER_INCLUDE });
    if (order.userId) {
      await tx.notification.create({
        data: {
          userId: order.userId,
          title: `Cập nhật đơn hàng #${order.id}`,
          message: `Đơn hàng #${order.id} đã chuyển sang trạng thái: ${ORDER_STATUS_LABELS[status]}!`,
          type: 'ORDER_STATUS',
          relatedOrderId: order.id,
        },
      });
    }
    return result;
  });
  res.json(serializeOrder(updated));
}));

module.exports = router;
