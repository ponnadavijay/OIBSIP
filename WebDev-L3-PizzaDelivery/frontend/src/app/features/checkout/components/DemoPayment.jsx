import { useEffect, useRef } from 'react';
import { formatPrice } from '../../../shared/utils/format.js';

/** Stands in for Razorpay while no test keys are configured. */
export function DemoPayment({ amount, busy, onSuccess, onCancel }) {
  const dialog = useRef(null);
  useEffect(() => {
    dialog.current.showModal();
  }, []);

  return (
    <dialog ref={dialog} className="dialog" aria-labelledby="demo-title" onCancel={onCancel}>
      <h2 id="demo-title">Demo payment</h2>
      <p>
        No money is taken. Choose Success to confirm this <strong>{formatPrice(amount / 100)}</strong> order.
      </p>
      <div className="row">
        <button type="button" className="button button--quiet" disabled={busy} onClick={onCancel}>
          Cancel
        </button>
        <button type="button" className="button" disabled={busy} onClick={onSuccess}>
          Success
        </button>
      </div>
    </dialog>
  );
}
