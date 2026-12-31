import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { SESSION_ENDED } from '../../shared/api/http.js';
import { clearToken, getToken, setToken } from '../../shared/api/session.js';
import { useCart } from '../cart/CartContext.jsx';
import { authApi } from './auth.api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const { clear: clearCart } = useCart();
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(Boolean(getToken()));

  useEffect(() => {
    const end = () => setUser(null);
    window.addEventListener(SESSION_ENDED, end);
    if (getToken()) {
      authApi
        .me()
        .then((data) => setUser(data.user))
        .catch(() => {})
        .finally(() => setLoading(false));
    }
    return () => window.removeEventListener(SESSION_ENDED, end);
  }, []);

  const login = useCallback(async (role, credentials) => {
    const data = await authApi.login[role](credentials);
    setToken(data.token);
    setUser(data.user);
  }, []);

  const logout = useCallback(() => {
    clearToken();
    clearCart();
    setUser(null);
  }, [clearCart]);

  const value = useMemo(() => ({ user, setUser, loading, login, logout }), [user, loading, login, logout]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
