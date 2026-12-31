import { useState } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { Notice } from '../../../shared/components/Feedback.jsx';
import { Field } from '../../../shared/components/Field.jsx';
import { PizzaArt } from '../../../shared/components/PizzaArt.jsx';
import { formatPrice } from '../../../shared/utils/format.js';
import { useAuth } from '../../auth/AuthContext.jsx';
import { completeDemoPayment, createOrder, verifyPayment } from '../checkout.api.js';
import { DemoPayment } from '../components/DemoPayment.jsx';
import { clearDraft, readDraft, toOrderBody } from '../draft.js';
import { openRazorpay } from '../razorpay.js';

export function CheckoutPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [draft] = useState(readDraft);
  const [quantity, setQuantity] = useState(1);
  const [demo, setDemo] = useState(null);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState(null);

  if (!draft) return <Navigate to={paths.menu} replace />;
  const { pizza } = draft;

  function finish() {
    clearDraft();
    navigate(paths.orders, { replace: true });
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
      const { payment } = await createOrder(toOrderBody(draft, { quantity, address, phone }));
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

  const rows = [
    ['Base', pizza.base.name],
    ['Sauce', pizza.sauce.name],
    ['Cheese', pizza.cheese.name],
    ['Vegetables', pizza.vegetables.map((v) => v.name).join(', ') || 'None'],
  ];

  return (
    <>
      <h1>Order summary</h1>
      <form className="checkout" onSubmit={pay}>
        <section className="checkout__pizza">
          <PizzaArt {...pizza} />
          <div>
            <h2>{pizza.name}</h2>
            <dl className="facts">
              {rows.map(([label, value]) => (
                <div key={label}>
                  <dt>{label}</dt>
                  <dd>{value}</dd>
                </div>
              ))}
            </dl>
          </div>
        </section>
        <section className="stack">
          <Field label="Quantity" as="select" value={quantity} onChange={(e) => setQuantity(Number(e.target.value))}>
            {Array.from({ length: 10 }, (_, i) => (
              <option key={i + 1}>{i + 1}</option>
            ))}
          </Field>
          <Field label="Delivery address" as="textarea" name="address" rows={3} minLength={10} maxLength={300} autoComplete="street-address" required />
          <Field label="Mobile number" name="phone" type="tel" inputMode="numeric" pattern="[6-9][0-9]{9}" title="Enter a 10-digit mobile number" autoComplete="tel-national" required />
          <p className="total">
            <span>
              {formatPrice(pizza.price)} × {quantity}
            </span>
            <strong className="price price--large">{formatPrice(pizza.price * quantity)}</strong>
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
