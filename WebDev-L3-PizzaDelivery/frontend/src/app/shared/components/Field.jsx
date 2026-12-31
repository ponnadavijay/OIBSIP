import { useId, useState } from 'react';
import { Icon } from './Icon.jsx';

export function Field({ label, hint, as: Control = 'input', type, ...props }) {
  const id = useId();
  const [shown, setShown] = useState(false);
  const isPassword = type === 'password';
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <div className="field__control">
        <Control id={id} type={isPassword && shown ? 'text' : type} aria-describedby={hint && `${id}-hint`} {...props} />
        {isPassword && (
          <button type="button" aria-label="Show password" aria-pressed={shown} onClick={() => setShown(!shown)}>
            <Icon name="eye" />
          </button>
        )}
      </div>
      {hint && (
        <small id={`${id}-hint`} className="muted">
          {hint}
        </small>
      )}
    </div>
  );
}
