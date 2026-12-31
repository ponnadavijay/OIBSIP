import { ApiError } from '../utils/ApiError.js';

const parse = (schema, value) => {
  const result = schema.safeParse(value ?? {});
  if (result.success) return result.data;
  const details = result.error.issues.map((i) => ({ field: i.path.join('.'), message: i.message }));
  throw new ApiError(400, details[0].message, details);
};

export const validate =
  ({ body, params }) =>
  (req, _res, next) => {
    if (params) parse(params, req.params);
    if (body) req.body = parse(body, req.body);
    next();
  };
