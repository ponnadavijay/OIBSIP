import { Router } from 'express';
import * as controller from './menu.controller.js';

export const menuRoutes = Router();

menuRoutes.get('/pizzas', controller.getPizzas);
menuRoutes.get('/ingredients', controller.getIngredients);
