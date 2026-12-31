const uses = (pizza, ...names) =>
  [pizza.base, pizza.sauce, pizza.cheese, ...pizza.vegetables].some((part) => names.includes(part.name));

/** Quick filters above the menu. `picture` is the pizza shown on the button. */
export const FILTERS = [
  { label: 'All', picture: 'Farm Stand', match: () => true },
  { label: 'Classic', picture: 'Margherita', match: (p) => uses(p, 'Tomato basil') },
  { label: 'Spicy', picture: 'Red Alert', match: (p) => uses(p, 'Spicy arrabbiata', 'Jalapeño') },
  { label: 'Paneer', picture: 'Paneer Smokehouse', match: (p) => uses(p, 'Paneer') },
  { label: 'Mushroom', picture: 'Garlic Mushroom', match: (p) => uses(p, 'Mushroom') },
  { label: 'Gluten free', picture: 'Green Room', match: (p) => uses(p, 'Gluten free') },
];

export const SORTS = {
  'Price: low to high': (a, b) => a.price - b.price,
  'Price: high to low': (a, b) => b.price - a.price,
  'Name: A to Z': (a, b) => a.name.localeCompare(b.name),
};
