import { useId } from 'react';

const GOLDEN_ANGLE = 137.5;
const PIECES = 26;

/** Spreads toppings evenly over the pizza, like seeds in a sunflower. */
const spots = Array.from({ length: PIECES }, (_, i) => {
  const radius = 8 + 58 * Math.sqrt((i + 0.5) / PIECES);
  const angle = (i * GOLDEN_ANGLE * Math.PI) / 180;
  return { x: 100 + radius * Math.cos(angle), y: 100 + radius * Math.sin(angle), turn: (i * 73) % 360 };
});

const cheeseSpots = [[78, 72, 26], [122, 78, 24], [100, 118, 30], [66, 112, 20], [138, 116, 20], [98, 58, 16], [104, 88, 22]];

function Topping({ shape, color }) {
  switch (shape) {
    case 'ring':
      return <circle r="6.5" fill="none" stroke={color} strokeWidth="3.4" />;
    case 'strip':
      return <path d="M-8 3 Q0 -7 8 3" fill="none" stroke={color} strokeWidth="4" strokeLinecap="round" />;
    case 'leaf':
      return <path d="M-10 0 Q0 -9 10 0 Q0 9 -10 0Z" fill={color} />;
    default:
      return <circle r="6" fill={color} stroke="#00000022" strokeWidth="1.5" />;
  }
}

/** Draws the pizza from its real ingredients. Missing parts are left out. */
export function PizzaArt({ base, sauce, cheese, vegetables = [], className = '' }) {
  const clip = useId();
  return (
    <svg viewBox="0 0 200 200" className={`pizza ${className}`} aria-hidden="true">
      {base ? (
        <>
          <circle cx="100" cy="100" r="96" fill={base.color} />
          <circle cx="100" cy="100" r="96" fill="none" stroke="#00000026" strokeWidth="5" />
        </>
      ) : (
        <circle cx="100" cy="100" r="94" fill="none" stroke="currentColor" strokeWidth="2.5" strokeDasharray="7 8" opacity=".45" />
      )}
      <clipPath id={clip}>
        <circle cx="100" cy="100" r="80" />
      </clipPath>
      <g clipPath={`url(#${clip})`}>
        {sauce && <circle cx="100" cy="100" r="80" fill={sauce.color} />}
        {cheese && cheeseSpots.map(([x, y, r]) => <circle key={`${x}-${y}`} cx={x} cy={y} r={r} fill={cheese.color} opacity=".92" />)}
        {vegetables.length > 0 &&
          spots.map(({ x, y, turn }, i) => {
            const veg = vegetables[i % vegetables.length];
            return (
              <g key={turn + x} transform={`translate(${x} ${y}) rotate(${turn})`}>
                <Topping shape={veg.shape} color={veg.color} />
              </g>
            );
          })}
      </g>
    </svg>
  );
}
