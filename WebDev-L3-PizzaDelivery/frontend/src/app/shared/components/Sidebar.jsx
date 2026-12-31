import { Link, NavLink } from 'react-router-dom';
import { useAuth } from '../../features/auth/AuthContext.jsx';
import { useCart } from '../../features/cart/CartContext.jsx';
import { homeOf, paths } from '../../routes/paths.js';
import { Icon } from './Icon.jsx';
import { Logo } from './Logo.jsx';

const LINKS = {
  user: [
    [paths.menu, 'Menu', 'menu'],
    [paths.builder, 'Build your own', 'build'],
    [paths.checkout, 'Cart', 'cart'],
    [paths.orders, 'My orders', 'orders'],
    [paths.profile, 'Profile', 'profile'],
  ],
  admin: [
    [paths.adminOverview, 'Overview', 'overview'],
    [paths.adminOrders, 'Orders', 'orders'],
    [paths.adminInventory, 'Inventory', 'inventory'],
    [paths.adminProfile, 'Profile', 'profile'],
  ],
};

export function Sidebar() {
  const { user, logout } = useAuth();
  const { count } = useCart();
  return (
    <aside className="sidebar">
      <Link to={homeOf(user)} className="brand">
        <Logo />
        <span>
          Slice Street
          {user.role === 'admin' && <small>Store admin</small>}
        </span>
      </Link>
      <nav aria-label="Main">
        {LINKS[user.role].map(([to, label, icon]) => (
          <NavLink key={to} to={to} end>
            <Icon name={icon} />
            <span>{label}</span>
            {to === paths.checkout && count > 0 && <b className="count">{count}</b>}
          </NavLink>
        ))}
      </nav>
      <button type="button" className="sidebar__logout" onClick={logout}>
        <Icon name="logout" />
        <span>Log out</span>
      </button>
    </aside>
  );
}
