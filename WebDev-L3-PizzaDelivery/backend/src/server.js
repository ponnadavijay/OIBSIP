import { createServer } from 'node:http';
import { app } from './app/app.js';
import { startLowStockJob } from './app/jobs/lowStock.job.js';
import { startRealtime } from './app/shared/services/realtime.js';
import { connectDb } from './config/db.js';
import { env } from './config/env.js';

await connectDb(env.MONGO_URI);
const server = createServer(app);
startRealtime(server);
startLowStockJob();
server.listen(env.PORT, () => console.log(`API ready on http://localhost:${env.PORT}`));
