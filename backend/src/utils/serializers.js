/**
 * Serializers: DB rows  ->  JSON whose shape is IDENTICAL to the Kotlin data classes
 * the Android app deserialises with Gson. Every non-null Kotlin field is always present.
 *
 *   Product       -> data class Product(id, name, brand, price, originalPrice?, imageUrl, category,
 *                                        spec?, stockQuantity, rating, reviewCount, description,
 *                                        isBestSeller, isFeatured)
 *   OrderItem     -> data class CartItem(id, product, quantity, selectedStringProduct?, stringTensionLbs?, selectedSize?)
 *   Order         -> data class Order(id, customerName, customerPhone, customerAddress, items, totalAmount,
 *                                      paymentMethod, status, createdAt "yyyy-MM-dd HH:mm", note?)
 *   User          -> data class User(id, name, email, role, token?)
 *   Notification  -> data class AppNotification(id, title, message, timestamp, isRead, type, relatedOrderId?)
 */

const TZ = process.env.TZ_DISPLAY || 'Asia/Ho_Chi_Minh';

function formatDateTime(date) {
  // "yyyy-MM-dd HH:mm" in shop timezone
  const parts = new Intl.DateTimeFormat('en-CA', {
    timeZone: TZ, year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', hour12: false,
  }).formatToParts(new Date(date));
  const get = (t) => parts.find((p) => p.type === t)?.value;
  const hour = get('hour') === '24' ? '00' : get('hour');
  return `${get('year')}-${get('month')}-${get('day')} ${hour}:${get('minute')}`;
}

function relativeTime(date) {
  const diffSec = Math.floor((Date.now() - new Date(date).getTime()) / 1000);
  if (diffSec < 60) return 'Vừa xong';
  const min = Math.floor(diffSec / 60);
  if (min < 60) return `${min} phút trước`;
  const hours = Math.floor(min / 60);
  if (hours < 24) return `${hours} giờ trước`;
  const days = Math.floor(hours / 24);
  if (days === 1) return 'Hôm qua';
  if (days < 7) return `${days} ngày trước`;
  return formatDateTime(date).slice(0, 10);
}

function serializeSpec(spec) {
  if (!spec) return null;
  const sizes = spec.shoeSizes
    ? spec.shoeSizes.split(',').map((s) => parseInt(s.trim(), 10)).filter((n) => !Number.isNaN(n))
    : null;
  return {
    weight: spec.weight ?? null,
    balance: spec.balance ?? null,
    flex: spec.flex ?? null,
    maxTensionLbs: spec.maxTensionLbs ?? null,
    stringGauge: spec.stringGauge ?? null,
    shoeSizes: sizes && sizes.length ? sizes : null,
  };
}

function serializeProduct(p) {
  return {
    id: p.id,
    name: p.name,
    brand: p.brand,
    price: p.price,
    originalPrice: p.originalPrice ?? null,
    imageUrl: p.imageUrl,
    category: p.category,
    spec: serializeSpec(p.spec),
    stockQuantity: p.stockQuantity,
    rating: p.rating,
    reviewCount: p.reviewCount,
    description: p.description,
    isBestSeller: p.isBestSeller,
    isFeatured: p.isFeatured,
    // extra fields (ignored by Gson, useful for admin / debugging)
    isActive: p.isActive,
    createdAt: p.createdAt,
    updatedAt: p.updatedAt,
  };
}

/** Product snapshot for an order line: use the live product but with the price paid at checkout. */
function snapshotProduct(product, id, name, price) {
  if (product) return { ...serializeProduct(product), name, price };
  return {
    id, name, brand: '', price, originalPrice: null, imageUrl: '', category: 'ACCESSORY', spec: null,
    stockQuantity: 0, rating: 5.0, reviewCount: 0, description: '', isBestSeller: false, isFeatured: false,
  };
}

function serializeOrderItem(item) {
  return {
    id: item.id,
    product: snapshotProduct(item.product, item.productId, item.productName, item.unitPrice),
    quantity: item.quantity,
    selectedStringProduct: item.stringProductId
      ? snapshotProduct(item.stringProduct, item.stringProductId, item.stringName, item.stringPrice)
      : null,
    stringTensionLbs: item.stringTensionLbs ?? null,
    selectedSize: item.selectedSize ?? null,
    lineTotal: item.lineTotal,
  };
}

function serializeOrder(o) {
  return {
    id: o.id,
    customerName: o.customerName,
    customerPhone: o.customerPhone,
    customerAddress: o.customerAddress,
    items: (o.items || []).map(serializeOrderItem),
    totalAmount: o.totalAmount,
    paymentMethod: o.paymentMethod,
    status: o.status,
    createdAt: formatDateTime(o.createdAt),
    note: o.note ?? null,
    // extra
    userId: o.userId ?? null,
    cancelReason: o.cancelReason ?? null,
    updatedAt: o.updatedAt,
  };
}

function serializeUser(u, token) {
  return {
    id: u.id,
    name: u.name,
    email: u.email,
    role: u.role,
    token: token ?? null,
    phone: u.phone ?? null,
    address: u.address ?? null,
  };
}

function serializeNotification(n) {
  return {
    id: n.id,
    title: n.title,
    message: n.message,
    timestamp: relativeTime(n.createdAt),
    isRead: n.isRead,
    type: n.type,
    relatedOrderId: n.relatedOrderId ?? null,
    createdAt: n.createdAt,
  };
}

const ORDER_INCLUDE = {
  items: { include: { product: { include: { spec: true } }, stringProduct: { include: { spec: true } } } },
};

module.exports = {
  formatDateTime,
  serializeProduct,
  serializeOrder,
  serializeUser,
  serializeNotification,
  ORDER_INCLUDE,
};
