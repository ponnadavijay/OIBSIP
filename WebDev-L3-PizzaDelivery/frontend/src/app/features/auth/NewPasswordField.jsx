import { Field } from '../../shared/components/Field.jsx';

export const NewPasswordField = ({ label }) => (
  <Field
    label={label}
    name="password"
    type="password"
    autoComplete="new-password"
    minLength={8}
    pattern=".*\d.*"
    title="Include at least one number"
    hint="At least 8 characters, with a number"
    required
  />
);
