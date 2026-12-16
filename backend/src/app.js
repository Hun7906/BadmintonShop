const path = require('path');
const express = require('express');
const cors = require('cors');
const morgan = require('morgan');
const prisma = require('./prisma');
const { notFound, errorHandler } = require('./middleware/errors');
const authRoutes = require('./routes/auth');
const productRoutes = require('./routes/products');
const orderRoutes = require('./routes/orders');
const { wishlist, notifications } = require('./routes/user-data');
const { reviews, sync, admin } = require('./routes/misc');
const { router: uploadRoutes, UPLOAD_DIR } = require('./routes/uploads');

const app = express();

app.use(cors());
app.use(express.json({ limit: '1mb' }));
if (process.env.NODE_ENV !== 'test') app.use(morgan('dev'));

app.get('/', (req, res) => res.json({ name: 'BadmintonShop API', version: '1.0.0', admin: '/admin', health: '/api/v1/health' }));

// Web Admin Portal (http://localhost:3000/admin)
const adminDir = path.join(__dirname, '..', 'public', 'admin');
app.get('/admin', (req, res) => res.sendFile(path.join(adminDir, 'index.html')));
app.use('/admin', express.static(adminDir));

// Uploaded product images (http://localhost:3000/uploads/<filename>)
app.use('/uploads', express.static(UPLOAD_DIR));

app.get('/api/v1/health', async (req, res) => {
  try {
    await prisma.$queryRaw`SELECT 1`;
    res.json({ status: 'ok', database: 'connected', time: new Date().toISOString() });
  } catch (e) {
    res.status(503).json({ status: 'error', database: 'disconnected', error: e.message });
  }
});

app.use('/api/v1/auth', authRoutes);
app.use('/api/v1/products/:productId/reviews', reviews);
app.use('/api/v1/products', productRoutes);
app.use('/api/v1/orders', orderRoutes);
app.use('/api/v1/wishlist', wishlist);
app.use('/api/v1/notifications', notifications);
app.use('/api/v1/sync', sync);
app.use('/api/v1/admin', admin);
app.use('/api/v1/uploads', uploadRoutes);

app.use(notFound);
app.use(errorHandler);

module.exports = app;
