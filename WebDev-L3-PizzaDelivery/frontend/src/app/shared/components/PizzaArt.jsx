import { useId } from 'react';

const GOLDEN_ANGLE = 137.5;
const PIECES = 30;

/** Spreads toppings evenly over the pizza, like seeds in a sunflower. */
const spots = Array.from({ length: PIECES }, (_, i) => {
  const radius = 7 + 62 * Math.sqrt((i + 0.5) / PIECES);
  const angle = (i * GOLDEN_ANGLE * Math.PI) / 180;
  return { x: 100 + radius * Math.cos(angle), y: 100 + radius * Math.sin(angle), turn: (i * 73) % 360 };
});

/** Dark blisters that an oven leaves around the crust. */
const blisters = Array.from({ length: 22 }, (_, i) => {
  const angle = ((i * 16.4 + ((i * 37) % 11)) * Math.PI) / 180;
  const radius = 86 + ((i * 7) % 6);
  return { x: 100 + radius * Math.cos(angle), y: 100 + radius * Math.sin(angle), r: 1.6 + ((i * 5) % 4) * 0.8 };
});

const cheeseSpots = [
  [74, 70, 25], [124, 74, 27], [100, 122, 29], [62, 112, 21], [142, 116, 22], [98, 50, 17], [102, 92, 24], [70, 142, 15], [134, 148, 14],
];
const SLICES = [0, 45, 90, 135];

function Topping({ name, shape, color }) {
  if (name === 'Mushroom') {
    return (
      <g>
        <path d="M-10 1C-10-9 10-9 10 1 10 4 4 4 3.5 3.5V9.5C3.5 12-3.5 12-3.5 9.5V3.5C-4 4-10 4-10 1Z" fill={color} />
        <path d="M-6 0C-4-4 4-4 6 0" fill="none" stroke="#6d5740" strokeWidth="1.3" opacity=".55" />
      </g>
    );
  }
  if (name === 'Tomato') {
    return (
      <g>
        <circle r="8.5" fill={color} />
        <circle r="6.3" fill="#ff8a6b" />
        {[0, 120, 240].map((turn) => (
          <ellipse key={turn} cx="0" cy="-3.3" rx="1.9" ry="2.3" fill={color} transform={`rotate(${turn})`} />
        ))}
      </g>
    );
  }
  switch (shape) {
    case 'ring':
      return (
        <g fill="none">
          <circle r="6.5" stroke={color} strokeWidth="3.6" />
          <path d="M-6.5-1.5A6.7 6.7 0 0 1 0-6.7" stroke="#fff" strokeWidth="1.2" strokeLinecap="round" opacity=".5" />
        </g>
      );
    case 'strip':
      return (
        <g fill="none" strokeLinecap="round">
          <path d="M-9 3Q0-8 9 3" stroke={color} strokeWidth="4.5" />
          <path d="M-7 1Q0-7 6 0" stroke="#fff" strokeWidth="1" opacity=".45" />
        </g>
      );
    case 'leaf':
      return (
        <g>
          <path d="M-12 0Q-2-11 12 0-2 11-12 0Z" fill={color} />
          <path d="M-10 0H9" stroke="#fff" strokeWidth=".9" opacity=".45" />
        </g>
      );
    default:
      return (
        <g fill={color} stroke="#0000002e" strokeWidth=".7">
          <circle cx="-3.5" cy="1" r="3.5" />
          <circle cx="3.5" cy="-1.5" r="3.5" />
          <circle cx="1.5" cy="4.5" r="3.2" />
        </g>
      );
  }
}

/** Draws the pizza from its real ingredients. Missing parts are left out. */
export function PizzaArt({ base, sauce, cheese, vegetables = [], className = '' }) {
  const id = useId();
  return (
    <svg viewBox="0 0 200 200" className={`pizza ${className}`} aria-hidden="true">
      <defs>
        <radialGradient id={`${id}crust`}>
          <stop offset=".72" stopColor="#5a2a08" stopOpacity="0" />
          <stop offset=".8" stopColor="#5a2a08" stopOpacity=".38" />
          <stop offset=".88" stopColor="#fff" stopOpacity=".28" />
          <stop offset="1" stopColor="#5a2a08" stopOpacity=".34" />
        </radialGradient>
        <radialGradient id={`${id}sauce`}>
          <stop offset=".7" stopColor="#000" stopOpacity="0" />
          <stop offset="1" stopColor="#000" stopOpacity=".28" />
        </radialGradient>
      </defs>
      {base ? (
        <>
          <circle cx="100" cy="100" r="97" fill={base.color} />
          <circle cx="100" cy="100" r="97" fill={`url(#${id}crust)`} />
          {blisters.map(({ x, y, r }) => (
            <circle key={x} cx={x} cy={y} r={r} fill="#5a2a08" opacity=".42" />
          ))}
        </>
      ) : (
        <circle cx="100" cy="100" r="94" fill="#ffffff26" stroke="currentColor" strokeWidth="2.5" strokeDasharray="7 8" />
      )}
      {sauce && (
        <>
          <circle cx="100" cy="100" r="81" fill={sauce.color} />
          <circle cx="100" cy="100" r="81" fill={`url(#${id}sauce)`} />
        </>
      )}
      {cheese &&
        cheeseSpots.map(([x, y, r]) => (
          <g key={`${x}-${y}`}>
            <circle cx={x} cy={y} r={r} fill={cheese.color} />
            <circle cx={x + r * 0.2} cy={y - r * 0.15} r={r * 0.3} fill="#c4722a" opacity=".22" />
          </g>
        ))}
      {vegetables.length > 0 &&
        spots.map(({ x, y, turn }, i) => {
          const veg = vegetables[i % vegetables.length];
          return (
            <g key={x} transform={`translate(${x} ${y}) rotate(${turn})`}>
              <Topping {...veg} />
            </g>
          );
        })}
      {sauce &&
        SLICES.map((turn) => (
          <path key={turn} d="M100 5V195" stroke="#3b1206" strokeWidth="1.1" opacity=".24" transform={`rotate(${turn} 100 100)`} />
        ))}
    </svg>
  );
}
