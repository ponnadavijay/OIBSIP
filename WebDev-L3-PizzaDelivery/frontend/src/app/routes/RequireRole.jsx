import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../features/auth/AuthContext.jsx';
import { Loading } from '../shared/components/Feedback.jsx';
import { paths } from './paths.js';

/** The API enforces roles too; this only decides which page to show. */
export function RequireRole({ role }) {
  const { user, loading } = useAuth();
  const location = useLocation();
  if (loading) return <Loading />;
  if (user?.role === role) return <Outlet />;
  const target = role === 'admin' ? paths.adminLogin : paths.login;
  return <Navigate to={target} replace state={{ from: location.pathname }} />;
}
