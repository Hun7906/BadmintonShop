class ApiError extends Error {
  constructor(status, message, details) {
    super(message);
    this.status = status;
    this.details = details;
  }
}

const asyncHandler = (fn) => (req, res, next) => Promise.resolve(fn(req, res, next)).catch(next);

/** Validate req[source] with a zod schema, replace it with the parsed value. */
const validate = (schema, source = 'body') => (req, res, next) => {
  const result = schema.safeParse(req[source]);
  if (!result.success) {
    const details = result.error.issues.map((i) => ({ field: i.path.join('.'), message: i.message }));
    return next(new ApiError(400, `Dữ liệu không hợp lệ: ${details.map((d) => `${d.field} - ${d.message}`).join('; ')}`, details));
  }
  req[source] = result.data;
  next();
};

function notFound(req, res) {
  res.status(404).json({ error: `Không tìm thấy endpoint ${req.method} ${req.originalUrl}` });
}

// eslint-disable-next-line no-unused-vars
function errorHandler(err, req, res, next) {
  if (err instanceof ApiError) {
    return res.status(err.status).json({ error: err.message, details: err.details });
  }
  if (err && err.type === 'entity.parse.failed') {
    return res.status(400).json({ error: 'JSON không hợp lệ' });
  }
  if (err && err.code === 'P2002') {
    return res.status(409).json({ error: 'Dữ liệu bị trùng (unique constraint)' });
  }
  if (err && err.code === 'P2025') {
    return res.status(404).json({ error: 'Không tìm thấy bản ghi' });
  }
  console.error(err);
  res.status(500).json({ error: 'Lỗi máy chủ nội bộ' });
}

module.exports = { ApiError, asyncHandler, validate, notFound, errorHandler };
