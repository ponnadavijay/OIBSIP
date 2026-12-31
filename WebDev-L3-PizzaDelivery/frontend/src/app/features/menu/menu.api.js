import { request } from '../../shared/api/http.js';

export const getPizzas = async () => (await request('/menu/pizzas')).pizzas;
export const getIngredients = async () => (await request('/menu/ingredients')).ingredients;
