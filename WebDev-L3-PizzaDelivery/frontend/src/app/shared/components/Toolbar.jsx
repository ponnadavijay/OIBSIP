import { useState } from 'react';
import { Link, useLocation, useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../../features/auth/AuthContext.jsx';
import { useCart } from '../../features/cart/CartContext.jsx';
import { paths } from '../../routes/paths.js';
import { Icon } from './Icon.jsx';
import { Logo } from './Logo.jsx';

/** Pages that filter their list by the `q` in the address. */
const SEARCH = {
  [paths.menu]: 'Search pizzas or ingredients',
  [paths.orders]: 'Search your orders',
  [paths.adminOrders]: 'Search by customer, phone or pizza',
  [paths.adminInventory]: 'Search stock',
};

/** Holds its own text, because the address updates a moment after each key press. */
function SearchBox({ pathname }) {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [text, setText] = useState(params.get('q') ?? '');

  function search(q) {
    setText(q);
    navigate({ pathname, search: q && `?${new URLSearchParams({ q })}` }, { replace: true });
  }

  return (
    <label className="search">
      <Icon name="search" />
      <span className="sr-only">{SEARCH[pathname]}</span>
      <input type="search" placeholder={SEARCH[pathname]} value={text} onChange={(e) => search(e.target.value)} />
    </label>
  );
}

export function Toolbar() {
  const { user, logout } = useAuth();
  const { count } = useCart();
  const { pathname } = useLocation();
  const isAdmin = user.role === 'admin';

  return (
    <header className="toolbar">
      <span className="toolbar__logo">
        <Logo />
      </span>
      {SEARCH[pathname] && <SearchBox key={pathname} pathname={pathname} />}
      <div className="toolbar__end">
        {!isAdmin && (
          <Link to={paths.checkout} className="toolbar__cart" aria-label={`Cart, ${count} items`}>
            <Icon name="cart" />
            {count > 0 && <b className="count">{count}</b>}
          </Link>
        )}
        <details className="account" key={pathname}>
          <summary>
            <span className="avatar">{user.name[0].toUpperCase()}</span>
            <span className="account__name">{user.name}</span>
            <Icon name="down" />
          </summary>
          <div className="account__menu">
            <p>
              <strong>{user.name}</strong>
              <span className="muted">{user.email}</span>
            </p>
            <Link to={isAdmin ? paths.adminProfile : paths.profile}>Your profile</Link>
            <Link to={isAdmin ? paths.adminOrders : paths.orders}>{isAdmin ? 'All orders' : 'Order history'}</Link>
            <button type="button" onClick={logout}>
              Log out
            </button>
          </div>
        </details>
      </div>
    </header>
  );
}
