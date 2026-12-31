import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { Notice } from '../../../shared/components/Feedback.jsx';
import { Field } from '../../../shared/components/Field.jsx';
import { formatPrice } from '../../../shared/utils/format.js';
import { useAuth } from '../../auth/AuthContext.jsx';
import { toOrderItem, useCart } from '../../cart/CartContext.jsx';
import { completeDemoPayment, createOrder, verifyPayment } from '../checkout.api.js';
import { CartLine } from '../components/CartLine.jsx';
import { DemoPayment } from '../components/DemoPayment.jsx';
import { openRazorpay } from '../razorpay.js';

export function CheckoutPage() {
  const { user } = useAuth();
  const { lines, count, total, clear } = useCart();
  const navigate = useNavigate();
  const [demo, setDemo] = useState(null);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState(null);

  if (!lines.length) {
    return (
      <section className="card empty-cart">
        <h1>Your cart is empty</h1>
        <p className="muted">Add a pizza from the menu, or build one from the base up.</p>
        <div className="row">
          <Link className="button" to={paths.menu}>
            See the menu
          </Link>
          <Link className="button button--quiet" to={paths.builder}>
            Build your own
          </Link>
        </div>
      </section>
    );
  }

  function finish() {
    navigate(paths.orders, { replace: true });
    clear();
  }

  /** Runs one payment step and shows any problem on the page. */
  async function run(step) {
    setBusy(true);
    setMessage(null);
    try {
      await step();
    } catch (error) {
      setDemo(null);
      setMessage(error.message);
    } finally {
      setBusy(false);
    }
  }

  function pay(event) {
    event.preventDefault();
    const { address, phone } = Object.fromEntries(new FormData(event.currentTarget));
    run(async () => {
      const { payment } = await createOrder({ items: lines.map(toOrderItem), address, phone });
      if (payment.mode === 'demo') return setDemo(payment);
      const result = await openRazorpay(payment, { ...user, phone });
      if (!result) return setMessage('Payment was not completed. Nothing has been ordered.');
      await verifyPayment(result);
      return finish();
    });
  }

  const confirmDemo = () =>
    run(async () => {
      await completeDemoPayment(demo.orderId);
      finish();
    });

  return (
    <>
      <h1>Order summary</h1>
      <form className="checkout" onSubmit={pay}>
        <section className="card stack">
          <h2>Delivery details</h2>
          <Field label="Delivery address" as="textarea" name="address" rows={3} defaultValue={user.address} minLength={10} maxLength={300} autoComplete="street-address" required />
          <Field label="Mobile number" name="phone" type="tel" inputMode="numeric" defaultValue={user.phone} pattern="[6-9][0-9]{9}" title="Enter a 10-digit mobile number" autoComplete="tel-national" required />
          {!user.address && (
            <p className="muted">
              Save these in <Link to={paths.profile}>your profile</Link> to skip typing them next time.
            </p>
          )}
        </section>
        <section className="card stack bill">
          <h2>
            Your cart <span className="muted">({count})</span>
          </h2>
          <ul>
            {lines.map((line) => (
              <CartLine key={line.key} line={line} />
            ))}
          </ul>
          <Link to={paths.menu}>Add more items</Link>
          <p className="total">
            <span>To pay</span>
            <strong className="price">{formatPrice(total)}</strong>
          </p>
          <Notice tone="error">{message}</Notice>
          <button className="button button--wide" disabled={busy}>
            {busy ? 'Please wait…' : 'Pay now'}
          </button>
        </section>
      </form>
      {demo && <DemoPayment amount={demo.amount} busy={busy} onSuccess={confirmDemo} onCancel={() => setDemo(null)} />}
    </>
  );
}
