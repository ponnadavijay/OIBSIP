import { Link, NavLink, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../../features/auth/AuthContext.jsx';
import { paths } from '../../routes/paths.js';

const LINKS = {
  user: [
    [paths.menu, 'Menu'],
    [paths.builder, 'Build your own'],
    [paths.orders, 'My orders'],
  ],
  admin: [
    [paths.adminOrders, 'Orders'],
    [paths.adminInventory, 'Inventory'],
  ],
};

export function Layout() {
  const { user, logout } = useAuth();
  const inAdmin = useLocation().pathname.startsWith('/admin');
  const home = user?.role === 'admin' ? paths.adminOrders : paths.menu;

  return (
    <>
      <header className="topbar">
        <div className="topbar__inner">
          <Link to={home} className="brand">
            Slice Street{inAdmin && <span className="brand__tag">Admin</span>}
          </Link>
          {user && (
            <nav className="nav" aria-label="Main">
              {LINKS[user.role].map(([to, label]) => (
                <NavLink key={to} to={to} end>
                  {label}
                </NavLink>
              ))}
              <button type="button" className="nav__logout" onClick={logout}>
                Log out
              </button>
            </nav>
          )}
        </div>
      </header>
      <main className="page">
        <Outlet />
      </main>
    </>
  );
}
