import { Server } from 'socket.io';
import { env } from '../../../config/env.js';
import { userFromToken } from '../middleware/auth.js';

let io;

/** Users join a private room; admins share one room. */
export function startRealtime(httpServer) {
  io = new Server(httpServer, { cors: { origin: env.CLIENT_URL } });
  io.use(async (socket, next) => {
    try {
      socket.data.user = await userFromToken(socket.handshake.auth.token);
      next();
    } catch (error) {
      next(error);
    }
  });
  io.on('connection', (socket) => {
    const { user } = socket.data;
    socket.join(user.role === 'admin' ? 'admins' : `user:${user.id}`);
  });
  return io;
}

export function broadcastOrder(order) {
  const payload = { id: String(order._id), status: order.status };
  io?.to(`user:${order.user._id ?? order.user}`).to('admins').emit('order:updated', payload);
}
