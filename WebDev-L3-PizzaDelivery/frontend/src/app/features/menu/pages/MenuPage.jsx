import { useState } from 'react';
import { Link } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { Loading, Notice } from '../../../shared/components/Feedback.jsx';
import { PizzaPicture } from '../../../shared/components/PizzaPicture.jsx';
import { useSearchFilter } from '../../../shared/utils/search.js';
import { useAuth } from '../../auth/AuthContext.jsx';
import { CartBar } from '../../cart/components/CartBar.jsx';
import { ActiveOrder } from '../../orders/components/ActiveOrder.jsx';
import { PizzaCard } from '../components/PizzaCard.jsx';
import { FILTERS, SORTS } from '../filters.js';
import { getPizzas } from '../menu.api.js';

export function MenuPage() {
  const { user } = useAuth();
  const { data: pizzas, error, loading } = useRequest(getPizzas);
  const matchesSearch = useSearchFilter();
  const [filter, setFilter] = useState(FILTERS[0]);
  const [sort, setSort] = useState(Object.keys(SORTS)[0]);

  const shown = pizzas
    ?.filter((p) => filter.match(p))
    .filter((p) => matchesSearch(p.name, p.description, p.sauce.name, p.cheese.name, ...p.vegetables.map((v) => v.name)))
    .toSorted(SORTS[sort]);

  return (
    <>
      <div className="heading">
        <h1>What are you having, {user.name.split(' ')[0]}?</h1>
        <Link className="button button--light" to={paths.builder}>
          Build your own
        </Link>
      </div>
      <ActiveOrder />
      <div className="cravings" role="group" aria-label="Filter the menu">
        {FILTERS.map((f) => (
          <button key={f.label} type="button" aria-pressed={f === filter} onClick={() => setFilter(f)}>
            <PizzaPicture name={f.picture} />
            {f.label}
          </button>
        ))}
      </div>
      <Notice tone="error">{error}</Notice>
      {loading && <Loading />}
      {shown && (
        <>
          <div className="heading">
            <p className="heading__count">
              {shown.length} {shown.length === 1 ? 'pizza' : 'pizzas'}, all vegetarian
            </p>
            <label className="sort">
              Sort by
              <select value={sort} onChange={(e) => setSort(e.target.value)}>
                {Object.keys(SORTS).map((name) => (
                  <option key={name}>{name}</option>
                ))}
              </select>
            </label>
          </div>
          {!shown.length && <p className="empty">No pizza matches. Try another word or filter.</p>}
          <div className="menu-grid">
            {shown.map((pizza) => (
              <PizzaCard key={pizza.id} pizza={pizza} />
            ))}
          </div>
        </>
      )}
      <CartBar />
    </>
  );
}
