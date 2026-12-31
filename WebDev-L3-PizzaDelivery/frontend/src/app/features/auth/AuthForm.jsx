import { useState } from 'react';
import { Notice } from '../../shared/components/Feedback.jsx';

/** Shared frame for the account pages: title, fields, submit and messages. */
export function AuthForm({ title, intro, submitLabel, onSubmit, children, footer }) {
  const [state, setState] = useState({ busy: false, error: null, done: null });

  async function handleSubmit(event) {
    event.preventDefault();
    const values = Object.fromEntries(new FormData(event.currentTarget));
    setState({ busy: true, error: null, done: null });
    try {
      const done = await onSubmit(values);
      setState({ busy: false, error: null, done });
    } catch (error) {
      setState({ busy: false, error: error.message, done: null });
    }
  }

  return (
    <section className="auth">
      <h1>{title}</h1>
      {intro && <p className="muted">{intro}</p>}
      {state.done ? (
        <Notice tone="success">{state.done}</Notice>
      ) : (
        <form className="stack" onSubmit={handleSubmit}>
          {children}
          <Notice tone="error">{state.error}</Notice>
          <button className="button button--wide" disabled={state.busy}>
            {state.busy ? 'Please wait…' : submitLabel}
          </button>
        </form>
      )}
      {footer && <div className="auth__footer">{footer}</div>}
    </section>
  );
}
