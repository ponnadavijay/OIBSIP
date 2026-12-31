import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';

const KEY = 'slice-street-cart';
export const MAX_QUANTITY = 10;
export const MAX_LINES = 10;

const CartContext = createContext(null);

/** Two custom pizzas with the same ingredients share one cart line. */
const lineKey = (kind, pizza) =>
  kind === 'menu'
    ? pizza.id
    : [pizza.base, pizza.sauce, pizza.cheese, ...pizza.vegetables.toSorted((a, b) => a.id.localeCompare(b.id))].map((p) => p.id).join('-');

/** What the server needs to price and check one line. */
export function toOrderItem({ kind, pizza, quantity }) {
  if (kind === 'menu') return { kind, pizzaId: pizza.id, quantity };
  return {
    kind,
    baseId: pizza.base.id,
    sauceId: pizza.sauce.id,
    cheeseId: pizza.cheese.id,
    vegetableIds: pizza.vegetables.map((v) => v.id),
    quantity,
  };
}

/** The cart is kept for this browser tab, so a refresh does not lose it. */
export function CartProvider({ children }) {
  const [lines, setLines] = useState(() => JSON.parse(sessionStorage.getItem(KEY) ?? '[]'));

  useEffect(() => sessionStorage.setItem(KEY, JSON.stringify(lines)), [lines]);

  const add = useCallback((kind, pizza) => {
    const key = lineKey(kind, pizza);
    setLines((current) => {
      if (!current.some((l) => l.key === key)) {
        return current.length < MAX_LINES ? [...current, { key, kind, pizza, quantity: 1 }] : current;
      }
      return current.map((l) => (l.key === key ? { ...l, quantity: Math.min(MAX_QUANTITY, l.quantity + 1) } : l));
    });
  }, []);

  const setQuantity = useCallback((key, quantity) => {
    setLines((current) =>
      quantity < 1 ? current.filter((l) => l.key !== key) : current.map((l) => (l.key === key ? { ...l, quantity } : l)),
    );
  }, []);

  const clear = useCallback(() => setLines([]), []);

  const value = useMemo(
    () => ({
      lines,
      count: lines.reduce((sum, l) => sum + l.quantity, 0),
      total: lines.reduce((sum, l) => sum + l.pizza.price * l.quantity, 0),
      isFull: lines.length >= MAX_LINES,
      add,
      setQuantity,
      clear,
    }),
    [lines, add, setQuantity, clear],
  );
  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export const useCart = () => useContext(CartContext);
