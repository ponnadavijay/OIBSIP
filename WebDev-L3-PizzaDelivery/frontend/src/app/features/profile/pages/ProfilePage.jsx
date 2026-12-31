import { useState } from 'react';
import { Notice } from '../../../shared/components/Feedback.jsx';
import { Field } from '../../../shared/components/Field.jsx';
import { setToken } from '../../../shared/api/session.js';
import { useAuth } from '../../auth/AuthContext.jsx';
import { NewPasswordField } from '../../auth/NewPasswordField.jsx';
import { authApi } from '../../auth/auth.api.js';

/** A card with a form that reports its own result. */
function ProfileForm({ title, submitLabel, onSubmit, children }) {
  const [state, setState] = useState({});

  async function submit(event) {
    event.preventDefault();
    const form = event.currentTarget;
    setState({ busy: true });
    try {
      setState({ tone: 'success', text: await onSubmit(Object.fromEntries(new FormData(form)), form) });
    } catch (error) {
      setState({ tone: 'error', text: error.message });
    }
  }

  return (
    <form className="card stack" onSubmit={submit}>
      <h2>{title}</h2>
      {children}
      <Notice tone={state.tone}>{state.text}</Notice>
      <div>
        <button className="button" disabled={state.busy}>
          {submitLabel}
        </button>
      </div>
    </form>
  );
}

export function ProfilePage() {
  const { user, setUser } = useAuth();

  async function saveDetails(values) {
    setUser((await authApi.updateMe({ phone: '', address: '', ...values })).user);
    return 'Profile saved';
  }

  async function changePassword(values, form) {
    const { token, message } = await authApi.changePassword(values);
    setToken(token);
    form.reset();
    return message;
  }

  return (
    <>
      <div className="profile-head">
        <span className="avatar">{user.name[0].toUpperCase()}</span>
        <div>
          <h1>{user.name}</h1>
          <p>
            {user.email}, {user.role === 'admin' ? 'store admin' : 'customer'}
          </p>
        </div>
      </div>
      <div className="two">
        <ProfileForm title="Your details" submitLabel="Save profile" onSubmit={saveDetails}>
          <Field label="Name" name="name" defaultValue={user.name} autoComplete="name" minLength={2} maxLength={60} required />
          {user.role === 'user' && (
            <>
              <Field label="Mobile number" name="phone" type="tel" inputMode="numeric" defaultValue={user.phone} pattern="[6-9][0-9]{9}" title="Enter a 10-digit mobile number" autoComplete="tel-national" />
              <Field label="Delivery address" as="textarea" name="address" rows={3} defaultValue={user.address} minLength={10} maxLength={300} autoComplete="street-address" hint="Filled in for you at checkout" />
            </>
          )}
        </ProfileForm>
        <ProfileForm title="Change password" submitLabel="Change password" onSubmit={changePassword}>
          <Field label="Current password" name="currentPassword" type="password" autoComplete="current-password" required />
          <NewPasswordField label="New password" />
        </ProfileForm>
      </div>
    </>
  );
}
