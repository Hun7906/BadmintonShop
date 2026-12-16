/* eslint-disable no-console */
require('dotenv').config({ quiet: true });
process.env.NODE_ENV = 'test';

const assert = require('assert');
const fs = require('fs');
const http = require('http');
const path = require('path');
const app = require('../src/app');
const prisma = require('../src/prisma');
const { UPLOAD_DIR } = require('../src/routes/uploads');

async function req(baseUrl, method, path, { token, body } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers.Authorization = `Bearer ${token}`;
  const res = await fetch(`${baseUrl}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  let json = null;
  try { json = text ? JSON.parse(text) : null; } catch { json = text; }
  return { status: res.status, data: json };
}

async function run() {
  const server = http.createServer(app);
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  const { port } = server.address();
  const baseUrl = `http://127.0.0.1:${port}`;

  try {
    // 1. Health & Web Admin portal
    const health = await req(baseUrl, 'GET', '/api/v1/health');
    assert.strictEqual(health.status, 200);
    assert.strictEqual(health.data.status, 'ok');

    const adminPage = await req(baseUrl, 'GET', '/admin');
    assert.strictEqual(adminPage.status, 200);
    assert.ok(String(adminPage.data).includes('BadmintonShop'), 'Web Admin HTML should be served at /admin');

    // 2. Login admin & customer
    const adminLogin = await req(baseUrl, 'POST', '/api/v1/auth/login', {
      body: { email: 'admin@badmintonshop.com', password: 'admin123' },
    });
    assert.strictEqual(adminLogin.status, 200);
    assert.strictEqual(adminLogin.data.user.role, 'ADMIN');
    const adminToken = adminLogin.data.token;

    const custLogin = await req(baseUrl, 'POST', '/api/v1/auth/login', {
      body: { email: 'an.nguyen@gmail.com', password: '123456' },
    });
    assert.strictEqual(custLogin.status, 200);
    assert.strictEqual(custLogin.data.user.role, 'CUSTOMER');
    const custToken = custLogin.data.token;

    // 3. Customer cannot create product (403)
    const forbidden = await req(baseUrl, 'POST', '/api/v1/products', {
      token: custToken,
      body: { name: 'Hack', brand: 'Yonex', price: 1000, category: 'RACKET', stockQuantity: 1 },
    });
    assert.strictEqual(forbidden.status, 403);

    // 4. Admin uploads a PNG image -> served statically under /uploads/...
    const tinyPng = Buffer.from(
      'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==',
      'base64',
    );
    const form = new FormData();
    form.append('image', new Blob([tinyPng], { type: 'image/png' }), 'test-racket.png');
    const uploadRes = await fetch(`${baseUrl}/api/v1/uploads`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${adminToken}` },
      body: form,
    });
    assert.strictEqual(uploadRes.status, 201);
    const uploaded = await uploadRes.json();
    assert.ok(uploaded.url.startsWith('/uploads/'), 'Uploaded image should return relative /uploads/ path');
    const imgFetch = await fetch(`${baseUrl}${uploaded.url}`);
    assert.strictEqual(imgFetch.status, 200);

    // 5. Admin creates a product with uploaded image -> customer immediately sees it in GET /products
    const syncBefore = await req(baseUrl, 'GET', '/api/v1/sync/state');
    const created = await req(baseUrl, 'POST', '/api/v1/products', {
      token: adminToken,
      body: {
        name: 'Smoke Test Racket 99',
        brand: 'Yonex',
        price: 3500000,
        originalPrice: 3800000,
        imageUrl: uploaded.url,
        category: 'RACKET',
        spec: { weight: 'U4', balance: 'HEAD_HEAVY', flex: 'STIFF', maxTensionLbs: 28 },
        stockQuantity: 10,
        description: 'Smoke test racket',
        isBestSeller: true,
        isFeatured: true,
      },
    });
    assert.strictEqual(created.status, 201);
    const prodId = created.data.id;

    const listAsCustomer = await req(baseUrl, 'GET', '/api/v1/products');
    assert.strictEqual(listAsCustomer.status, 200);
    assert.ok(listAsCustomer.data.some((p) => p.id === prodId), 'Customer should see newly added product');

    const syncAfter = await req(baseUrl, 'GET', '/api/v1/sync/state');
    assert.notStrictEqual(syncBefore.data.products, syncAfter.data.products, 'Sync version should change');

    // 5. Customer places order for the new product -> stock decrements
    const orderRes = await req(baseUrl, 'POST', '/api/v1/orders', {
      token: custToken,
      body: {
        customerName: 'Nguyễn Văn An',
        customerPhone: '0908123456',
        customerAddress: '123 Nguyễn Trãi, Q5, TP.HCM',
        paymentMethod: 'VIETQR',
        items: [{ productId: prodId, quantity: 2 }],
      },
    });
    assert.strictEqual(orderRes.status, 201);
    assert.strictEqual(orderRes.data.totalAmount, 7000000);
    const orderId = orderRes.data.id;

    const prodAfterOrder = await req(baseUrl, 'GET', `/api/v1/products/${prodId}`);
    assert.strictEqual(prodAfterOrder.data.stockQuantity, 8);

    // 6. Admin updates order status -> customer gets notification
    const statusRes = await req(baseUrl, 'PUT', `/api/v1/orders/${orderId}/status?status=SHIPPING`, {
      token: adminToken,
    });
    assert.strictEqual(statusRes.status, 200);
    assert.strictEqual(statusRes.data.status, 'SHIPPING');

    // 7. Wishlist toggle
    const wishRes = await req(baseUrl, 'POST', `/api/v1/wishlist/${prodId}/toggle`, { token: custToken });
    assert.strictEqual(wishRes.status, 200);
    assert.strictEqual(wishRes.data.favorite, true);

    // 7b. Reviews: customer posts, lists, and deletes own review
    const reviewPost = await req(baseUrl, 'POST', `/api/v1/products/${prodId}/reviews`, {
      token: custToken,
      body: { rating: 4, comment: 'Đánh rất đầm tay!', stringUsed: 'Exbolt 65 - 11kg' },
    });
    assert.strictEqual(reviewPost.status, 201);
    const reviewId = reviewPost.data.id;
    assert.strictEqual(reviewPost.data.authorName, 'Nguyễn Văn An');

    const reviewList = await req(baseUrl, 'GET', `/api/v1/products/${prodId}/reviews`);
    assert.strictEqual(reviewList.status, 200);
    assert.ok(reviewList.data.some((r) => r.id === reviewId));

    const reviewDel = await req(baseUrl, 'DELETE', `/api/v1/products/${prodId}/reviews/${reviewId}`, {
      token: custToken,
    });
    assert.strictEqual(reviewDel.status, 204);

    // 8. Admin soft-deletes product -> disappears from public list, order remains intact
    const delRes = await req(baseUrl, 'DELETE', `/api/v1/products/${prodId}`, { token: adminToken });
    assert.strictEqual(delRes.status, 204);

    const listAfterDel = await req(baseUrl, 'GET', '/api/v1/products');
    assert.ok(!listAfterDel.data.some((p) => p.id === prodId));

    // Clean up smoke-test records & uploaded file
    await prisma.notification.deleteMany({ where: { relatedOrderId: orderId } });
    await prisma.order.delete({ where: { id: orderId } });
    await prisma.product.delete({ where: { id: prodId } });
    const uploadedFile = path.join(UPLOAD_DIR, uploaded.filename);
    if (fs.existsSync(uploadedFile)) fs.unlinkSync(uploadedFile);

    console.log('✅ All API smoke tests passed!');
  } finally {
    server.close();
    await prisma.$disconnect();
  }
}

run().catch((err) => {
  console.error('❌ Smoke test failed:', err);
  process.exit(1);
});
