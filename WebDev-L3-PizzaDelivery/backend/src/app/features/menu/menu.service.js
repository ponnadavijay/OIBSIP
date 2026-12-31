import { InventoryItem } from '../inventory/inventory.model.js';
import { Pizza } from './pizza.model.js';

const FIELDS = 'name category price color shape stock';

/** Customers see whether something is available, not the exact stock. */
const publicItem = (item) => ({
  id: item.id,
  name: item.name,
  category: item.category,
  price: item.price,
  color: item.color,
  shape: item.shape,
  available: item.stock > 0,
});

export async function listPizzas() {
  const pizzas = await Pizza.find().sort('price').populate('base sauce cheese vegetables', FIELDS);
  return pizzas.map((pizza) => {
    const parts = [pizza.base, pizza.sauce, pizza.cheese, ...pizza.vegetables];
    return {
      id: pizza.id,
      name: pizza.name,
      description: pizza.description,
      price: pizza.price,
      base: publicItem(pizza.base),
      sauce: publicItem(pizza.sauce),
      cheese: publicItem(pizza.cheese),
      vegetables: pizza.vegetables.map(publicItem),
      available: parts.every((part) => part.stock > 0),
    };
  });
}

export async function listIngredients() {
  const items = await InventoryItem.find().sort('price name');
  const groups = { base: [], sauce: [], cheese: [], vegetable: [] };
  items.forEach((item) => groups[item.category].push(publicItem(item)));
  return groups;
}
