import { Link } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { Field } from '../../../shared/components/Field.jsx';
import { AuthForm } from '../AuthForm.jsx';
import { NewPasswordField } from '../NewPasswordField.jsx';
import { authApi } from '../auth.api.js';

export const RegisterPage = () => (
  <AuthForm
    title="Create your account"
    submitLabel="Create account"
    onSubmit={async (values) => (await authApi.register(values)).message}
    footer={<Link to={paths.login}>Already have an account? Log in</Link>}
  >
    <Field label="Name" name="name" autoComplete="name" minLength={2} maxLength={60} required />
    <Field label="Email" name="email" type="email" autoComplete="email" required />
    <NewPasswordField label="Password" />
  </AuthForm>
);
