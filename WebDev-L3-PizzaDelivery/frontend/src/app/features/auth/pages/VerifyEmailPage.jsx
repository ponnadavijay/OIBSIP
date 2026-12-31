import { Link, useSearchParams } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { AuthForm } from '../AuthForm.jsx';
import { authApi } from '../auth.api.js';

/** Uses a button, because some email scanners open links and would use up the token. */
export function VerifyEmailPage() {
  const [params] = useSearchParams();
  return (
    <AuthForm
      title="Confirm your email"
      intro="One click and your account is ready."
      submitLabel="Confirm email"
      onSubmit={async () => (await authApi.verifyEmail({ token: params.get('token') ?? '' })).message}
      footer={<Link to={paths.login}>Go to log in</Link>}
    />
  );
}
