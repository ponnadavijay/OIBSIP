/**
 * Creates an element. Children are added as text, never as HTML, so titles and
 * messages typed by members cannot run scripts.
 */
export function h(tag, props, ...children) {
  const element = document.createElement(tag);
  for (const [key, value] of Object.entries(props ?? {})) {
    if (value === null || value === undefined || value === false) continue;
    if (key.startsWith('on')) element.addEventListener(key.slice(2), value);
    else element.setAttribute(key, value === true ? '' : value);
  }
  element.append(...children.flat(Infinity).filter((c) => c || c === 0));
  return element;
}

/** Creates an SVG element. Text is added as text, never as HTML. */
export function s(tag, props, ...children) {
  const element = document.createElementNS('http://www.w3.org/2000/svg', tag);
  for (const [key, value] of Object.entries(props)) element.setAttribute(key, value);
  element.append(...children.flat());
  return element;
}

let timer;
export function toast(text) {
  const box = document.getElementById('toast');
  box.textContent = text;
  box.className = 'is-visible';
  clearTimeout(timer);
  timer = setTimeout(() => (box.className = ''), 4000);
}

const dates = new Intl.DateTimeFormat('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
export const formatDate = (iso) => dates.format(new Date(`${iso}T00:00:00`));
