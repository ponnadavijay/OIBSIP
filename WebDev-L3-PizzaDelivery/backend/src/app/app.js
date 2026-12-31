import cors from 'cors';
import express from 'express';
import helmet from 'helmet';
import { env } from '../config/env.js';
import { apiRoutes } from './routes.js';
import { errorHandler, notFound } from './shared/middleware/errorHandler.js';

export const app = express();

app.use(helmet());
app.use(cors({ origin: env.CLIENT_URL }));
app.use(express.json({ limit: '20kb' }));
app.use('/api', apiRoutes);
app.use(notFound);
app.use(errorHandler);
