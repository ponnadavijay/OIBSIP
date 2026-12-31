const item = (category) => (name, price, color, shape) => ({ category, name, price, color, shape });
const base = item('base');
const sauce = item('sauce');
const cheese = item('cheese');
const veg = item('vegetable');

export const ingredients = [
  base('Classic hand-tossed', 120, '#e2b36b'),
  base('Thin crust', 130, '#d49a4e'),
  base('Whole wheat', 140, '#b07b43'),
  base('Cheese burst', 190, '#f0c667'),
  base('Gluten free', 180, '#e9cf9c'),
  sauce('Tomato basil', 30, '#c8321f'),
  sauce('Spicy arrabbiata', 35, '#a51f14'),
  sauce('Creamy garlic', 40, '#f1e6c4'),
  sauce('Basil pesto', 50, '#5f8a35'),
  sauce('Smoky barbecue', 40, '#6e2a17'),
  cheese('Mozzarella', 60, '#fbeec1'),
  cheese('Cheddar', 60, '#f6b73c'),
  cheese('Paneer', 70, '#fffaf0'),
  cheese('Vegan cheese', 80, '#f3dc94'),
  veg('Red onion', 20, '#a8497a', 'ring'),
  veg('Capsicum', 20, '#3f9142', 'strip'),
  veg('Tomato', 20, '#e2442f', 'disc'),
  veg('Mushroom', 35, '#c9b091', 'disc'),
  veg('Sweet corn', 25, '#ffd23f', 'disc'),
  veg('Black olives', 35, '#2b2730', 'ring'),
  veg('Jalapeño', 30, '#6fa32c', 'ring'),
  veg('Basil leaves', 25, '#2f7d3b', 'leaf'),
];

/** [name, description, price, base, sauce, cheese, vegetables] */
export const pizzas = [
  ['Margherita', 'Tomato, mozzarella and fresh basil. Nothing to hide behind.', 229, 'Classic hand-tossed', 'Tomato basil', 'Mozzarella', ['Basil leaves']],
  ['Farm Stand', 'Onion, capsicum, tomato and sweet corn on whole wheat.', 299, 'Whole wheat', 'Tomato basil', 'Mozzarella', ['Red onion', 'Capsicum', 'Tomato', 'Sweet corn']],
  ['Paneer Smokehouse', 'Paneer, onion and capsicum over smoky barbecue sauce.', 329, 'Classic hand-tossed', 'Smoky barbecue', 'Paneer', ['Red onion', 'Capsicum']],
  ['Garlic Mushroom', 'Mushrooms and olives on creamy garlic, baked thin.', 319, 'Thin crust', 'Creamy garlic', 'Mozzarella', ['Mushroom', 'Black olives']],
  ['Red Alert', 'Arrabbiata, jalapeño and onion with melted cheddar.', 309, 'Thin crust', 'Spicy arrabbiata', 'Cheddar', ['Jalapeño', 'Red onion']],
  ['Green Room', 'Pesto, vegan cheese, tomato, olives and basil. Gluten free.', 379, 'Gluten free', 'Basil pesto', 'Vegan cheese', ['Tomato', 'Black olives', 'Basil leaves']],
];
