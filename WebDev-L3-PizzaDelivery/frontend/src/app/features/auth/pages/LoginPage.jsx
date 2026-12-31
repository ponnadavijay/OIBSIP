import { useState } from 'react';
import { Link, Navigate, NavLink, useLocation } from 'react-router-dom';
import { homeOf, paths } from '../../../routes/paths.js';
import { Notice } from '../../../shared/components/Feedback.jsx';
import { Field } from '../../../shared/components/Field.jsx';
import { useAuth } from '../AuthContext.jsx';
import { AuthForm } from '../AuthForm.jsx';
import { authApi } from '../auth.api.js';

export function LoginPage({ role }) {
  const { user, login } = useAuth();
  const { state } = useLocation();
  const [unconfirmed, setUnconfirmed] = useState(null);
  const [resent, setResent] = useState(null);
  const isAdmin = role === 'admin';

  if (user) {
    const home = homeOf(user);
    return <Navigate to={user.role === role ? (state?.from ?? home) : home} replace />;
  }

  async function submit(values) {
    try {
      await login(role, values);
    } catch (error) {
      setUnconfirmed(error.status === 403 ? values.email : null);
      throw error;
    }
  }

  async function resend() {
    try {
      setResent((await authApi.resendVerification({ email: unconfirmed })).message);
    } catch (error) {
      setResent(error.message);
    }
  }

  return (
    <AuthForm
      title={isAdmin ? 'Store admin' : 'Log in to order'}
      intro={isAdmin ? 'Manage orders and stock.' : 'Hot pizza is a few taps away.'}
      tabs={
        <nav className="tabs" aria-label="Account type">
          <NavLink to={paths.login}>Customer</NavLink>
          <NavLink to={paths.adminLogin}>Admin</NavLink>
        </nav>
      }
      submitLabel="Log in"
      onSubmit={submit}
      footer={
        <>
          {unconfirmed && !resent && (
            <button type="button" className="link" onClick={resend}>
              Send the confirmation email again
            </button>
          )}
          <Notice>{resent}</Notice>
          <Link to={paths.forgotPassword}>Forgot your password?</Link>
          {!isAdmin && <Link to={paths.register}>Create an account</Link>}
        </>
      }
    >
      <Field label="Email" name="email" type="email" autoComplete="email" required />
      <Field label="Password" name="password" type="password" autoComplete="current-password" required />
    </AuthForm>
  );
}
