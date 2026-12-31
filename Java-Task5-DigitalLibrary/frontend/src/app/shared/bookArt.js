import { s } from './dom.js';

/** Draws a cover for every book, so none needs an image file. */

/** [background, pattern, text] */
const PALETTES = [
  ['#c8402a', '#f3a712', '#fff6e0'],
  ['#14532d', '#8fc93a', '#f4ffe3'],
  ['#1f3c88', '#f7b32b', '#ffffff'],
  ['#f2b134', '#c8402a', '#33180a'],
  ['#6a2c5b', '#f28f79', '#fff0ea'],
  ['#0e6e78', '#f6d55c', '#f2ffff'],
  ['#e9dcc3', '#1f3c88', '#1b2745'],
  ['#23252f', '#e4572e', '#ffffff'],
];

/** The same title always gives the same number, so a book keeps its look. */
function hash(text) {
  let value = 7;
  for (const letter of text) value = (value * 31 + letter.codePointAt(0)) >>> 0;
  return value;
}

const range = (count) => Array.from({ length: count }, (_, i) => i);

const PATTERNS = [
  // Rising sun
  (color) => range(9).map((i) => s('path', { d: 'M60 180L52 60H68Z', fill: color, transform: `rotate(${i * 22 - 88} 60 180)` })),
  // Rings
  (color) => range(5).map((i) => s('circle', { cx: 96, cy: 150, r: 14 + i * 16, fill: 'none', stroke: color, 'stroke-width': 7 })),
  // Arches
  (color) => range(3).flatMap((i) => range(2).map((j) =>
    s('path', { d: `M${i * 40 + 4} ${130 + j * 34}v-8a16 16 0 0 1 32 0v8Z`, fill: color }))),
  // Waves
  (color) => range(5).map((i) =>
    s('path', { d: `M-10 ${112 + i * 16}q17.5-15 35 0t35 0 35 0 35 0`, fill: 'none', stroke: color, 'stroke-width': 6 })),
  // Steps
  (color) => range(6).map((i) => s('rect', { x: i * 20, y: 170 - i * 13, width: 20.6, height: 20 + i * 13, fill: color })),
];

function wrap(title, width = 11) {
  const lines = [''];
  for (const word of title.split(/\s+/)) {
    const last = lines[lines.length - 1];
    if (last && `${last} ${word}`.length > width) lines.push(word);
    else lines[lines.length - 1] = last ? `${last} ${word}` : word;
  }
  return lines.length > 5 ? [...lines.slice(0, 4), `${lines[4]}…`] : lines;
}

const shorten = (text, max) => (text.length > max ? `${text.slice(0, max - 1).trim()}…` : text);

export function cover({ title, author = '' }) {
  const seed = hash(title);
  const [background, color, text] = PALETTES[seed % PALETTES.length];
  const lines = wrap(title);
  const size = Math.min(19, 175 / Math.max(...lines.map((line) => line.length)));
  return s('svg', { class: 'cover', viewBox: '0 0 120 180', 'aria-hidden': 'true' },
    s('rect', { width: 120, height: 180, fill: background }),
    PATTERNS[(seed >>> 4) % PATTERNS.length](color),
    s('rect', { width: 120, height: 100, fill: background }),
    lines.map((line, i) =>
      s('text', { class: 'cover__title', x: 12, y: 26 + i * size * 1.12, 'font-size': size, fill: text }, line)),
    s('text', { class: 'cover__author', x: 12, y: 95, 'font-size': 7.5, fill: text }, shorten(author, 27)),
    s('rect', { width: 5, height: 180, fill: '#000', opacity: 0.18 }));
}
