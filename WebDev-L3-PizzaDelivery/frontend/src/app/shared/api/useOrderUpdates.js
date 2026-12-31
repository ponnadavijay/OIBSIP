import { useEffect } from 'react';
import { io } from 'socket.io-client';
import { getToken } from './session.js';

/** Calls `onChange` for each live order update, and after a reconnect. */
export function useOrderUpdates(onChange) {
  useEffect(() => {
    const socket = io({ auth: { token: getToken() } });
    socket.on('order:updated', onChange);
    // Updates sent while offline are missed, so refresh once back online.
    socket.io.on('reconnect', onChange);
    return () => {
      socket.io.off('reconnect', onChange);
      socket.disconnect();
    };
  }, [onChange]);
}
