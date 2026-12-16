// Enum values MUST match the Kotlin enum names in the Android app
// (app/src/main/java/com/example/badmintonshop/data/model/*.kt)

const ROLES = ['CUSTOMER', 'ADMIN'];
const PRODUCT_CATEGORIES = ['RACKET', 'SHOES', 'STRING', 'APPAREL', 'ACCESSORY'];
const RACKET_WEIGHTS = ['U3', 'U4', 'U5'];
const RACKET_BALANCES = ['HEAD_HEAVY', 'EVEN_BALANCE', 'HEAD_LIGHT'];
const RACKET_FLEXES = ['STIFF', 'MEDIUM', 'FLEXIBLE'];
const PAYMENT_METHODS = ['CASH', 'VIETQR'];
const ORDER_STATUSES = ['PREPARING', 'SHIPPING', 'COMPLETED', 'CANCELLED'];
const NOTIFICATION_TYPES = ['ORDER_STATUS', 'PROMOTION', 'SYSTEM'];

const ORDER_STATUS_LABELS = {
  PREPARING: 'Đang chuẩn bị hàng',
  SHIPPING: 'Đang giao hàng',
  COMPLETED: 'Giao hàng thành công',
  CANCELLED: 'Đã hủy',
};

// Allowed order status transitions (admin)
const ORDER_TRANSITIONS = {
  PREPARING: ['SHIPPING', 'COMPLETED', 'CANCELLED'],
  SHIPPING: ['COMPLETED', 'CANCELLED', 'PREPARING'],
  COMPLETED: [],
  CANCELLED: [],
};

module.exports = {
  ROLES,
  PRODUCT_CATEGORIES,
  RACKET_WEIGHTS,
  RACKET_BALANCES,
  RACKET_FLEXES,
  PAYMENT_METHODS,
  ORDER_STATUSES,
  NOTIFICATION_TYPES,
  ORDER_STATUS_LABELS,
  ORDER_TRANSITIONS,
};
