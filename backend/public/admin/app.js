/* global fetch, localStorage, document, window */
const TOKEN_KEY = 'badmintonshop_admin_token';

const CATEGORY_LABELS = {
  RACKET: 'Vợt Cầu Lông',
  SHOES: 'Giày Cầu Lông',
  STRING: 'Cước Đan Vợt',
  APPAREL: 'Quần Áo Thể Thao',
  ACCESSORY: 'Phụ Kiện',
};

const ORDER_STATUS_META = {
  PREPARING: { label: 'Đang chuẩn bị hàng', cls: 'badge-amber' },
  SHIPPING: { label: 'Đang giao hàng', cls: 'badge-blue' },
  COMPLETED: { label: 'Giao hàng thành công', cls: 'badge-green' },
  CANCELLED: { label: 'Đã hủy', cls: 'badge-red' },
};

const state = {
  token: localStorage.getItem(TOKEN_KEY),
  user: null,
  products: [],
  orders: [],
  users: [],
};

const $ = (id) => document.getElementById(id);

function formatVnd(n) {
  return `${Number(n || 0).toLocaleString('vi-VN')} ₫`;
}

function escapeHtml(str) {
  return String(str ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

let toastTimer;
function showToast(msg) {
  const el = $('toast');
  el.textContent = msg;
  el.classList.remove('hidden');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.add('hidden'), 3200);
}

async function api(path, { method = 'GET', body } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (state.token) headers.Authorization = `Bearer ${state.token}`;
  const res = await fetch(path, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });
  if (res.status === 204) return null;
  const data = await res.json().catch(() => null);
  if (!res.ok) {
    throw new Error(data?.error || `Lỗi máy chủ (HTTP ${res.status})`);
  }
  return data;
}

// ==================== AUTH ====================
async function boot() {
  if (state.token) {
    try {
      const me = await api('/api/v1/auth/me');
      if (me && me.role === 'ADMIN') {
        state.user = me;
        showApp();
        await loadAllData();
        return;
      }
    } catch {
      // Token expired or invalid
    }
    localStorage.removeItem(TOKEN_KEY);
    state.token = null;
  }
  showLogin();
}

function showLogin() {
  $('app-view').classList.add('hidden');
  $('login-view').classList.remove('hidden');
}

function showApp() {
  $('login-view').classList.add('hidden');
  $('app-view').classList.remove('hidden');
  $('admin-user-label').textContent = `${state.user.name} (${state.user.email})`;
}

$('login-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  const errEl = $('login-error');
  errEl.classList.add('hidden');
  $('login-btn').disabled = true;
  try {
    const res = await api('/api/v1/auth/login', {
      method: 'POST',
      body: {
        email: $('login-email').value.trim(),
        password: $('login-password').value,
      },
    });
    if (res.user.role !== 'ADMIN') {
      throw new Error('Tài khoản này không có quyền Quản trị viên (ADMIN).');
    }
    state.token = res.token;
    state.user = res.user;
    localStorage.setItem(TOKEN_KEY, res.token);
    showApp();
    await loadAllData();
    showToast('🎉 Đăng nhập trang quản trị thành công!');
  } catch (err) {
    errEl.textContent = err.message;
    errEl.classList.remove('hidden');
  } finally {
    $('login-btn').disabled = false;
  }
});

$('logout-btn').addEventListener('click', () => {
  localStorage.removeItem(TOKEN_KEY);
  state.token = null;
  state.user = null;
  showLogin();
});

// ==================== DATA LOADING ====================
async function loadAllData() {
  try {
    const [stats, products, orders, users] = await Promise.all([
      api('/api/v1/admin/stats'),
      api('/api/v1/products'),
      api('/api/v1/orders'),
      api('/api/v1/admin/users'),
    ]);
    state.products = products;
    state.orders = orders;
    state.users = users;
    renderStats(stats);
    renderProducts();
    renderOrders();
    renderUsers();
  } catch (err) {
    showToast(`❌ ${err.message}`);
  }
}

function renderStats(stats) {
  $('stat-revenue').textContent = formatVnd(stats.totalRevenue);
  $('stat-preparing').textContent = `${stats.ordersByStatus?.PREPARING || 0} đơn`;
  $('stat-products').textContent = `${stats.productCount} mẫu`;
  $('stat-customers').textContent = `${stats.customerCount} người`;

  const banner = $('low-stock-banner');
  if (stats.lowStockProducts?.length) {
    const list = stats.lowStockProducts
      .map((p) => `${escapeHtml(p.name)} (còn ${p.stockQuantity})`)
      .join(' • ');
    banner.innerHTML = `⚠️ <strong>Sắp hết hàng:</strong> ${list}`;
    banner.classList.remove('hidden');
  } else {
    banner.classList.add('hidden');
  }
}

// ==================== PRODUCTS ====================
function renderProducts() {
  const q = $('product-search').value.trim().toLowerCase();
  const cat = $('product-category-filter').value;
  const filtered = state.products.filter((p) => {
    const matchCat = !cat || p.category === cat;
    const matchQ = !q || p.name.toLowerCase().includes(q) || p.brand.toLowerCase().includes(q);
    return matchCat && matchQ;
  });

  const tbody = $('products-tbody');
  if (!filtered.length) {
    tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;color:#9ca3af;padding:24px;">Không có sản phẩm nào.</td></tr>';
    return;
  }

  tbody.innerHTML = filtered.map((p) => `
    <tr>
      <td>
        <div class="prod-cell">
          <img class="prod-thumb" src="${escapeHtml(p.imageUrl)}" alt="" onerror="this.style.visibility='hidden'" />
          <div>
            <div class="prod-name">${escapeHtml(p.name)}</div>
            <div class="prod-brand">${escapeHtml(p.brand)} • ID: ${escapeHtml(p.id)}</div>
          </div>
        </div>
      </td>
      <td><span class="badge badge-gray">${escapeHtml(CATEGORY_LABELS[p.category] || p.category)}</span></td>
      <td>
        <div style="font-weight:700;color:#6ee7b7;">${formatVnd(p.price)}</div>
        ${p.originalPrice ? `<div style="font-size:11px;color:#9ca3af;text-decoration:line-through;">${formatVnd(p.originalPrice)}</div>` : ''}
      </td>
      <td>
        <span class="badge ${p.stockQuantity <= 5 ? 'badge-red' : 'badge-green'}">${p.stockQuantity} món</span>
      </td>
      <td>
        ${p.isFeatured ? '<span class="badge badge-blue">Nổi bật</span>' : ''}
        ${p.isBestSeller ? '<span class="badge badge-amber">Bán chạy</span>' : ''}
      </td>
      <td class="text-right">
        <button class="btn btn-outline btn-sm" data-edit="${escapeHtml(p.id)}">Sửa</button>
        <button class="btn btn-danger-outline btn-sm" data-delete="${escapeHtml(p.id)}">Xóa</button>
      </td>
    </tr>
  `).join('');

  tbody.querySelectorAll('[data-edit]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const prod = state.products.find((p) => p.id === btn.dataset.edit);
      if (prod) openProductModal(prod);
    });
  });

  tbody.querySelectorAll('[data-delete]').forEach((btn) => {
    btn.addEventListener('click', () => deleteProduct(btn.dataset.delete));
  });
}

$('product-search').addEventListener('input', renderProducts);
$('product-category-filter').addEventListener('change', renderProducts);

// Modal
function toggleSpecSection(category) {
  $('spec-racket').classList.toggle('hidden', category !== 'RACKET');
  $('spec-string').classList.toggle('hidden', category !== 'STRING');
  $('spec-shoes').classList.toggle('hidden', category !== 'SHOES');
}

$('prod-category').addEventListener('change', (e) => toggleSpecSection(e.target.value));

function openProductModal(product = null) {
  $('modal-error').classList.add('hidden');
  $('modal-title').textContent = product ? 'Chỉnh Sửa Sản Phẩm' : 'Thêm Sản Phẩm Mới';
  $('prod-id').value = product?.id || '';
  $('prod-name').value = product?.name || '';
  $('prod-brand').value = product?.brand || 'Yonex';
  $('prod-category').value = product?.category || 'RACKET';
  $('prod-price').value = product?.price ?? 4000000;
  $('prod-original-price').value = product?.originalPrice ?? '';
  $('prod-stock').value = product?.stockQuantity ?? 10;
  setProductImagePreview(product?.imageUrl || '');
  $('prod-image-file').value = '';
  $('prod-desc').value = product?.description || 'Sản phẩm cầu lông chính hãng chất lượng cao.';
  $('prod-featured').checked = product ? Boolean(product.isFeatured) : true;
  $('prod-bestseller').checked = product ? Boolean(product.isBestSeller) : false;

  $('spec-weight').value = product?.spec?.weight || 'U4';
  $('spec-balance').value = product?.spec?.balance || 'HEAD_HEAVY';
  $('spec-flex').value = product?.spec?.flex || 'STIFF';
  $('spec-tension').value = product?.spec?.maxTensionLbs || 28;
  $('spec-gauge').value = product?.spec?.stringGauge || '0.65mm';
  $('spec-sizes').value = product?.spec?.shoeSizes?.join(',') || '39,40,41,42,43';

  toggleSpecSection($('prod-category').value);
  $('product-modal').classList.remove('hidden');
}

function closeProductModal() {
  $('product-modal').classList.add('hidden');
}

function setProductImagePreview(url, statusText) {
  $('prod-image').value = url || '';
  const preview = $('prod-image-preview');
  const clearBtn = $('clear-image-btn');
  if (url) {
    preview.src = url;
    preview.classList.remove('hidden');
    clearBtn.classList.remove('hidden');
    $('upload-status').textContent = statusText || 'Đã có ảnh sản phẩm. Có thể chọn ảnh khác để thay thế.';
  } else {
    preview.src = '';
    preview.classList.add('hidden');
    clearBtn.classList.add('hidden');
    $('upload-status').textContent = statusText || 'Kéo thả ảnh vào đây hoặc bấm chọn file (.png, .jpeg, .webp...)';
  }
}

async function uploadProductImage(file) {
  if (!file) return;
  const errEl = $('modal-error');
  errEl.classList.add('hidden');
  $('upload-status').textContent = `⏳ Đang tải "${file.name}" lên server...`;
  $('save-product-btn').disabled = true;

  try {
    const formData = new FormData();
    formData.append('image', file);
    const res = await fetch('/api/v1/uploads', {
      method: 'POST',
      headers: state.token ? { Authorization: `Bearer ${state.token}` } : {},
      body: formData,
    });
    const data = await res.json().catch(() => null);
    if (!res.ok) throw new Error(data?.error || `Tải ảnh thất bại (HTTP ${res.status})`);
    setProductImagePreview(data.url, `✅ Đã tải lên: ${file.name}`);
  } catch (err) {
    $('upload-status').textContent = '❌ Tải ảnh thất bại. Vui lòng thử lại.';
    errEl.textContent = err.message;
    errEl.classList.remove('hidden');
  } finally {
    $('save-product-btn').disabled = false;
  }
}

$('pick-image-btn').addEventListener('click', () => $('prod-image-file').click());
$('prod-image-file').addEventListener('change', (e) => {
  const file = e.target.files?.[0];
  if (file) uploadProductImage(file);
});
$('clear-image-btn').addEventListener('click', () => {
  $('prod-image-file').value = '';
  setProductImagePreview('');
});

const dropzone = $('upload-dropzone');
dropzone.addEventListener('dragover', (e) => {
  e.preventDefault();
  dropzone.classList.add('drag-over');
});
dropzone.addEventListener('dragleave', () => dropzone.classList.remove('drag-over'));
dropzone.addEventListener('drop', (e) => {
  e.preventDefault();
  dropzone.classList.remove('drag-over');
  const file = e.dataTransfer?.files?.[0];
  if (file) uploadProductImage(file);
});

$('open-add-product-btn').addEventListener('click', () => openProductModal(null));
$('close-modal-btn').addEventListener('click', closeProductModal);
$('cancel-modal-btn').addEventListener('click', closeProductModal);

$('product-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  const errEl = $('modal-error');
  errEl.classList.add('hidden');
  $('save-product-btn').disabled = true;

  const id = $('prod-id').value.trim();
  const category = $('prod-category').value;
  let spec = null;
  if (category === 'RACKET') {
    spec = {
      weight: $('spec-weight').value,
      balance: $('spec-balance').value,
      flex: $('spec-flex').value,
      maxTensionLbs: Number($('spec-tension').value) || 28,
    };
  } else if (category === 'STRING') {
    spec = { stringGauge: $('spec-gauge').value.trim() || '0.65mm' };
  } else if (category === 'SHOES') {
    const sizes = $('spec-sizes').value.split(',').map((s) => parseInt(s.trim(), 10)).filter((n) => !Number.isNaN(n));
    spec = { shoeSizes: sizes.length ? sizes : [39, 40, 41, 42, 43] };
  }

  const origVal = $('prod-original-price').value.trim();
  const payload = {
    name: $('prod-name').value.trim(),
    brand: $('prod-brand').value.trim(),
    category,
    price: Number($('prod-price').value),
    originalPrice: origVal ? Number(origVal) : null,
    stockQuantity: Number($('prod-stock').value),
    imageUrl: $('prod-image').value.trim(),
    description: $('prod-desc').value.trim(),
    isFeatured: $('prod-featured').checked,
    isBestSeller: $('prod-bestseller').checked,
    spec,
  };

  try {
    if (id) {
      await api(`/api/v1/products/${encodeURIComponent(id)}`, { method: 'PUT', body: payload });
      showToast('✅ Đã cập nhật sản phẩm!');
    } else {
      await api('/api/v1/products', { method: 'POST', body: payload });
      showToast('✅ Đã thêm sản phẩm mới! App khách hàng sẽ tự cập nhật.');
    }
    closeProductModal();
    await loadAllData();
  } catch (err) {
    errEl.textContent = err.message;
    errEl.classList.remove('hidden');
  } finally {
    $('save-product-btn').disabled = false;
  }
});

async function deleteProduct(id) {
  const prod = state.products.find((p) => p.id === id);
  if (!window.confirm(`Xóa sản phẩm "${prod?.name || id}"?`)) return;
  try {
    await api(`/api/v1/products/${encodeURIComponent(id)}`, { method: 'DELETE' });
    showToast('🗑️ Đã xóa sản phẩm!');
    await loadAllData();
  } catch (err) {
    showToast(`❌ ${err.message}`);
  }
}

// ==================== ORDERS ====================
function renderOrders() {
  const statusFilter = $('order-status-filter').value;
  const filtered = state.orders.filter((o) => !statusFilter || o.status === statusFilter);
  const wrap = $('orders-list');

  if (!filtered.length) {
    wrap.innerHTML = '<div class="order-card" style="text-align:center;color:#9ca3af;">Chưa có đơn hàng nào.</div>';
    return;
  }

  wrap.innerHTML = filtered.map((o) => {
    const meta = ORDER_STATUS_META[o.status] || { label: o.status, cls: 'badge-gray' };
    const itemsHtml = (o.items || []).map((it) => {
      const extra = [
        it.selectedStringProduct ? `Đan cước: ${escapeHtml(it.selectedStringProduct.name)}${it.stringTensionLbs ? ` (${it.stringTensionLbs} lbs)` : ''}` : '',
        it.selectedSize ? `Size: ${escapeHtml(it.selectedSize)}` : '',
      ].filter(Boolean).join(' • ');
      return `<div>• <strong>${escapeHtml(it.product.name)}</strong> x${it.quantity} — ${formatVnd(it.lineTotal)}${extra ? ` <span style="color:#fcd34d;">(${extra})</span>` : ''}</div>`;
    }).join('');

    const statusBtns = Object.entries(ORDER_STATUS_META).map(([key, m]) => `
      <button class="status-chip ${o.status === key ? 'active' : ''}" data-order="${escapeHtml(o.id)}" data-status="${key}">
        ${escapeHtml(m.label)}
      </button>
    `).join('');

    return `
      <div class="order-card">
        <div class="order-top">
          <div>
            <span class="order-id">${escapeHtml(o.id)}</span>
            <span class="muted" style="margin-left:8px;">${escapeHtml(o.createdAt)} • ${escapeHtml(o.paymentMethod)}</span>
          </div>
          <div>
            <strong style="color:#6ee7b7;margin-right:10px;">${formatVnd(o.totalAmount)}</strong>
            <span class="badge ${meta.cls}">${escapeHtml(meta.label)}</span>
          </div>
        </div>
        <div class="order-meta">
          <div>👤 <strong>${escapeHtml(o.customerName)}</strong> (${escapeHtml(o.customerPhone)})</div>
          <div>📍 ${escapeHtml(o.customerAddress)}</div>
          ${o.note ? `<div style="color:#fcd34d;">📝 Ghi chú: ${escapeHtml(o.note)}</div>` : ''}
          ${o.cancelReason ? `<div style="color:#fca5a5;">❌ Lý do hủy: ${escapeHtml(o.cancelReason)}</div>` : ''}
        </div>
        ${itemsHtml ? `<div class="order-items">${itemsHtml}</div>` : ''}
        <div class="order-actions">${statusBtns}</div>
      </div>
    `;
  }).join('');

  wrap.querySelectorAll('[data-order]').forEach((btn) => {
    btn.addEventListener('click', () => updateOrderStatus(btn.dataset.order, btn.dataset.status));
  });
}

$('order-status-filter').addEventListener('change', renderOrders);

async function updateOrderStatus(orderId, status) {
  try {
    await api(`/api/v1/orders/${encodeURIComponent(orderId)}/status?status=${encodeURIComponent(status)}`, {
      method: 'PUT',
    });
    showToast(`✅ Đã cập nhật đơn #${orderId}`);
    await loadAllData();
  } catch (err) {
    showToast(`❌ ${err.message}`);
  }
}

// ==================== USERS ====================
function renderUsers() {
  $('users-tbody').innerHTML = state.users.map((u) => `
    <tr>
      <td><strong>${escapeHtml(u.name)}</strong></td>
      <td>${escapeHtml(u.email)}</td>
      <td><span class="badge ${u.role === 'ADMIN' ? 'badge-amber' : 'badge-blue'}">${escapeHtml(u.role)}</span></td>
      <td>${escapeHtml(u.phone || '—')}</td>
      <td>${u._count?.orders ?? 0}</td>
    </tr>
  `).join('');
}

// ==================== NAVIGATION & REFRESH ====================
document.querySelectorAll('.nav-item').forEach((btn) => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.nav-item').forEach((b) => b.classList.remove('active'));
    btn.classList.add('active');
    const target = btn.dataset.tab;
    ['products', 'orders', 'users'].forEach((t) => {
      $(`tab-${t}`).classList.toggle('hidden', t !== target);
    });
  });
});

$('refresh-all-btn').addEventListener('click', async () => {
  await loadAllData();
  showToast('🔄 Đã làm mới dữ liệu từ server!');
});

boot();
