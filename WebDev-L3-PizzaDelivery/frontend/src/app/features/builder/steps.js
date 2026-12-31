export const STEPS = [
  { key: 'base', title: 'Pick a base', label: 'Base' },
  { key: 'sauce', title: 'Spread a sauce', label: 'Sauce' },
  { key: 'cheese', title: 'Choose a cheese', label: 'Cheese' },
  { key: 'vegetable', title: 'Add vegetables', label: 'Vegetables', multiple: true },
];

export const buildPrice = ({ base, sauce, cheese, vegetables }) =>
  [base, sauce, cheese, ...vegetables].reduce((sum, item) => sum + (item?.price ?? 0), 0);
