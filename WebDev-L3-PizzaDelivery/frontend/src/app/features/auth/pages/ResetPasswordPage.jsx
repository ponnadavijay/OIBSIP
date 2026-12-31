import { Link, useSearchParams } from 'react-router-dom';
import { paths } from '../../../routes/paths.js';
import { AuthForm } from '../AuthForm.jsx';
import { NewPasswordField } from '../NewPasswordField.jsx';
import { authApi } from '../auth.api.js';

export function ResetPasswordPage() {
  const [params] = useSearchParams();
  const token = params.get('token') ?? '';
  return (
    <AuthForm
      title="Choose a new password"
      submitLabel="Change password"
      onSubmit={async ({ password }) => (await authApi.resetPassword({ token, password })).message}
      footer={<Link to={paths.login}>Go to log in</Link>}
    >
      <NewPasswordField label="New password" />
    </AuthForm>
  );
}
