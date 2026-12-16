const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const express = require('express');
const multer = require('multer');
const { requireAuth, requireAdmin } = require('../middleware/auth');
const { ApiError } = require('../middleware/errors');

const router = express.Router();

const UPLOAD_DIR = path.join(__dirname, '..', '..', 'uploads');
fs.mkdirSync(UPLOAD_DIR, { recursive: true });

const ALLOWED_MIME_TO_EXT = {
  'image/png': '.png',
  'image/jpeg': '.jpg',
  'image/jpg': '.jpg',
  'image/webp': '.webp',
  'image/gif': '.gif',
  'image/avif': '.avif',
};

const storage = multer.diskStorage({
  destination: (req, file, cb) => cb(null, UPLOAD_DIR),
  filename: (req, file, cb) => {
    const ext = ALLOWED_MIME_TO_EXT[file.mimetype] || path.extname(file.originalname).toLowerCase() || '.png';
    const rand = crypto.randomBytes(6).toString('hex');
    cb(null, `prod_${Date.now()}_${rand}${ext}`);
  },
});

const upload = multer({
  storage,
  limits: { fileSize: 5 * 1024 * 1024 }, // 5 MB max
  fileFilter: (req, file, cb) => {
    if (ALLOWED_MIME_TO_EXT[file.mimetype]) {
      cb(null, true);
    } else {
      cb(new ApiError(400, 'Chỉ hỗ trợ file ảnh định dạng .png, .jpg, .jpeg, .webp, .gif, .avif'));
    }
  },
});

// POST /api/v1/uploads   (ADMIN) -> { url: "/uploads/prod_xxx.png", filename }
router.post('/', requireAuth, requireAdmin, (req, res, next) => {
  upload.single('image')(req, res, (err) => {
    if (err) {
      if (err instanceof multer.MulterError && err.code === 'LIMIT_FILE_SIZE') {
        return next(new ApiError(400, 'Kích thước ảnh tối đa là 5MB'));
      }
      return next(err);
    }
    if (!req.file) {
      return next(new ApiError(400, 'Vui lòng chọn file ảnh để tải lên'));
    }
    res.status(201).json({
      url: `/uploads/${req.file.filename}`,
      filename: req.file.filename,
    });
  });
});

module.exports = { router, UPLOAD_DIR };
