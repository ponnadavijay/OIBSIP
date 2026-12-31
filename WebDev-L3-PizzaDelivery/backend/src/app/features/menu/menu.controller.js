import * as menuService from './menu.service.js';

export async function getPizzas(_req, res) {
  res.json({ pizzas: await menuService.listPizzas() });
}

export async function getIngredients(_req, res) {
  res.json({ ingredients: await menuService.listIngredients() });
}
