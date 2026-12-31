import { Link } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { Field } from '../../../shared/components/Field.jsx';
import { AuthForm } from '../AuthForm.jsx';
import { authApi } from '../auth.api.js';

export const ForgotPasswordPage = () => (
  <AuthForm
    title="Reset your password"
    intro="We will email you a link that works for one hour."
    submitLabel="Send reset link"
    onSubmit={async (values) => (await authApi.forgotPassword(values)).message}
    footer={<Link to={paths.login}>Back to log in</Link>}
  >
    <Field label="Email" name="email" type="email" autoComplete="email" required />
  </AuthForm>
);
