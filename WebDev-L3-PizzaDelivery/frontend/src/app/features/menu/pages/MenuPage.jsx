import { Link, useNavigate } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { useRequest } from '../../../shared/api/useRequest.js';
import { Loading, Notice } from '../../../shared/components/Feedback.jsx';
import { useAuth } from '../../auth/AuthContext.jsx';
import { saveDraft } from '../../checkout/draft.js';
import { ActiveOrder } from '../../orders/components/ActiveOrder.jsx';
import { PizzaCard } from '../components/PizzaCard.jsx';
import { getPizzas } from '../menu.api.js';

export function MenuPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const { data: pizzas, error, loading } = useRequest(getPizzas);

  function order(pizza) {
    saveDraft({ kind: 'menu', pizza });
    navigate(paths.checkout);
  }

  return (
    <>
      <ActiveOrder />
      <div className="page-head">
        <h1>What are you having, {user.name.split(' ')[0]}?</h1>
        <Link className="button button--quiet" to={paths.builder}>
          Build your own
        </Link>
      </div>
      <Notice tone="error">{error}</Notice>
      {loading && <Loading />}
      <div className="menu-grid">
        {pizzas?.map((pizza) => (
          <PizzaCard key={pizza.id} pizza={pizza} onOrder={order} />
        ))}
      </div>
    </>
  );
}
