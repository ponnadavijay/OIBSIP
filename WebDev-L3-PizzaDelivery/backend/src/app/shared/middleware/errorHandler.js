import { ApiError } from '../utils/ApiError.js';

export const notFound = (req) => {
  throw new ApiError(404, `No route for ${req.method} ${req.path}`);
};

// Express recognises error handlers by their four arguments.
// eslint-disable-next-line no-unused-vars
export function errorHandler(error, _req, res, _next) {
  const status = error.status ?? 500;
  if (status >= 500) console.error(error);
  res.status(status).json({
    message: status >= 500 ? 'Something went wrong. Please try again.' : error.message,
    ...(error.details && { details: error.details }),
  });
}
