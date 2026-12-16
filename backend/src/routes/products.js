const express = require('express');
const { z } = require('zod');
const prisma = require('../prisma');
const { asyncHandler, validate, ApiError } = require('../middleware/errors');
const { optionalAuth, requireAuth, requireAdmin } = require('../middleware/auth');
const { serializeProduct } = require('../utils/serializers');
const {
  PRODUCT_CATEGORIES, RACKET_WEIGHTS, RACKET_BALANCES, RACKET_FLEXES,
} = require('../constants');

const router = express.Router();

// ---------- validation (accepts the exact JSON Gson produces from Kotlin `Product`) ----------
const toBool = z.preprocess((v) => {
  if (typeof v === 'string') return ['true', '1', 'yes'].includes(v.toLowerCase());
  if (typeof v === 'number') return v !== 0;
  return v;
}, z.boolean());

const money = z.coerce.number().min(0, 'Giá phải >= 0');

const specSchema = z.object({
  weight: z.enum(RACKET_WEIGHTS).nullish(),
  balance: z.enum(RACKET_BALANCES).nullish(),
  flex: z.enum(RACKET_FLEXES).nullish(),
  maxTensionLbs: z.coerce.number().int().min(10).max(40).nullish(),
  stringGauge: z.string().trim().max(20).nullish(),
  shoeSizes: z.array(z.coerce.number().int().min(20).max(50)).nullish(),
}).nullish();

const productBase = {
  name: z.string().trim().min(1, 'Tên sản phẩm không được để trống').max(200),
  brand: z.string().trim().min(1).max(50),
  price: money,
  originalPrice: money.nullish(),
  imageUrl: z.string().trim().max(1000).default(''),
  category: z.preprocess((v) => (typeof v === 'string' ? v.toUpperCase() : v), z.enum(PRODUCT_CATEGORIES)),
  spec: specSchema,
  stockQuantity: z.coerce.number().int().min(0, 'Tồn kho phải >= 0'),
  rating: z.coerce.number().min(0).max(5).optional(),
  reviewCount: z.coerce.number().int().min(0).optional(),
  description: z.string().max(5000).default(''),
  isBestSeller: toBool.default(false),
  isFeatured: toBool.default(false),
  isActive: toBool.optional(),
};

const createSchema = z.object({
  id: z.string().trim().regex(/^[A-Za-z0-9_-]{1,64}$/, 'id chỉ gồm chữ, số, _ và -').optional(),
  ...productBase,
});

const updateSchema = z.object(Object.fromEntries(
  Object.entries(productBase).map(([k, v]) => [k, v.optional()]),
)).passthrough(); // ignore unknown keys such as `id`

const listQuery = z.object({
  category: z.string().optional(),
  brand: z.string().optional(),
  search: z.string().optional(),
  includeInactive: z.string().optional(),
});

function specData(spec) {
  return {
    weight: spec.weight ?? null,
    balance: spec.balance ?? null,
    flex: spec.flex ?? null,
    maxTensionLbs: spec.maxTensionLbs ?? null,
    stringGauge: spec.stringGauge ?? null,
    shoeSizes: spec.shoeSizes?.length ? spec.shoeSizes.join(',') : null,
  };
}

const INCLUDE = { spec: true };

// GET /api/v1/products?category=&brand=&search=   (public)
// Admin may add includeInactive=true to also see soft-deleted products.
router.get('/', optionalAuth, validate(listQuery, 'query'), asyncHandler(async (req, res) => {
  const { category, brand, search, includeInactive } = req.query;
  const isAdmin = req.user?.role === 'ADMIN';
  const where = {};
  if (!(isAdmin && includeInactive === 'true')) where.isActive = true;
  if (category) where.category = category.toUpperCase();
  if (brand) where.brand = brand;
  if (search) {
    where.OR = [
      { name: { contains: search } },
      { brand: { contains: search } },
      { description: { contains: search } },
    ];
  }
  const products = await prisma.product.findMany({
    where, include: INCLUDE, orderBy: [{ createdAt: 'desc' }, { name: 'asc' }],
  });
  res.json(products.map(serializeProduct));
}));

// GET /api/v1/products/:id   (public)
router.get('/:id', asyncHandler(async (req, res) => {
  const product = await prisma.product.findUnique({ where: { id: req.params.id }, include: INCLUDE });
  if (!product || !product.isActive) throw new ApiError(404, 'Không tìm thấy sản phẩm');
  res.json(serializeProduct(product));
}));

// POST /api/v1/products   (ADMIN)
router.post('/', requireAuth, requireAdmin, validate(createSchema), asyncHandler(async (req, res) => {
  const { id, spec, ...data } = req.body;
  if (id && await prisma.product.findUnique({ where: { id } })) {
    throw new ApiError(409, `Sản phẩm với id "${id}" đã tồn tại`);
  }
  const product = await prisma.product.create({
    data: {
      ...(id ? { id } : {}),
      ...data,
      ...(spec ? { spec: { create: specData(spec) } } : {}),
    },
    include: INCLUDE,
  });
  res.status(201).json(serializeProduct(product));
}));

// PUT /api/v1/products/:id   (ADMIN) - partial update allowed
router.put('/:id', requireAuth, requireAdmin, validate(updateSchema), asyncHandler(async (req, res) => {
  const existing = await prisma.product.findUnique({ where: { id: req.params.id } });
  if (!existing) throw new ApiError(404, 'Không tìm thấy sản phẩm');

  const { spec, id: _ignored, ...rest } = req.body;
  const data = Object.fromEntries(
    Object.entries(rest).filter(([k, v]) => v !== undefined && k in productBase),
  );

  const product = await prisma.product.update({
    where: { id: req.params.id },
    data: {
      ...data,
      ...(spec !== undefined
        ? (spec === null
          ? { spec: { delete: !!(await prisma.productSpec.findUnique({ where: { productId: req.params.id } })) } }
          : { spec: { upsert: { create: specData(spec), update: specData(spec) } } })
        : {}),
    },
    include: INCLUDE,
  });
  res.json(serializeProduct(product));
}));

// DELETE /api/v1/products/:id   (ADMIN) - soft delete, keeps order history intact
router.delete('/:id', requireAuth, requireAdmin, asyncHandler(async (req, res) => {
  const existing = await prisma.product.findUnique({ where: { id: req.params.id } });
  if (!existing) throw new ApiError(404, 'Không tìm thấy sản phẩm');
  await prisma.$transaction([
    prisma.product.update({ where: { id: req.params.id }, data: { isActive: false } }),
    prisma.favorite.deleteMany({ where: { productId: req.params.id } }),
  ]);
  res.status(204).end();
}));

module.exports = router;
