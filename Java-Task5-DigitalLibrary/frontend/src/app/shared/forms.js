import { h, toast } from './dom.js';
import { icon } from './icon.js';
import { endSession, session } from './session.js';

let ids = 0;

/** Lets people check the password they typed. */
function showButton(control) {
  const button = h('button', { type: 'button', class: 'field__show', 'aria-label': 'Show password', 'aria-pressed': 'false' }, icon('eye'));
  button.addEventListener('click', () => {
    const show = control.type === 'password';
    control.type = show ? 'text' : 'password';
    button.setAttribute('aria-pressed', String(show));
  });
  return button;
}

export function field(label, props, tag = 'input') {
  const id = `field-${++ids}`;
  const { value, ...rest } = props;
  const control = h(tag, { id, ...rest });
  if (value !== undefined) control.value = value;
  return h('div', { class: 'field' },
    h('label', { for: id }, label),
    h('div', { class: 'field__control' }, control, props.type === 'password' && showButton(control)));
}

/** Runs an action with the button disabled. Returns the error, if any. */
async function run(button, action) {
  button.disabled = true;
  try {
    await action();
    return null;
  } catch (error) {
    if (error.status === 401 && session.user) endSession();
    return error;
  } finally {
    button.disabled = false;
  }
}

/** A form that shows server messages above its button. */
export function form(submitLabel, fields, onSubmit) {
  const message = h('p', { class: 'message message--error', role: 'alert', hidden: true });
  const button = h('button', null, submitLabel);
  return h('form', {
    class: 'form',
    onsubmit: async (event) => {
      event.preventDefault();
      const values = Object.fromEntries(new FormData(event.target));
      const error = await run(button, () => onSubmit(values, event.target));
      message.hidden = !error;
      message.textContent = error?.message ?? '';
    },
  }, fields, message, button);
}

/** A button for one action, such as "Return". Problems appear as a toast. */
export function actionButton(label, action, props = {}) {
  const button = h('button', { type: 'button', ...props }, label);
  button.addEventListener('click', async () => {
    const error = await run(button, action);
    if (error) toast(error.message);
  });
  return button;
}
