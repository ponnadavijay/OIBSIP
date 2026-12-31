import mongoose from 'mongoose';

const ingredient = { type: mongoose.Schema.Types.ObjectId, ref: 'InventoryItem', required: true };

const pizzaSchema = new mongoose.Schema({
  name: { type: String, required: true, unique: true },
  description: { type: String, required: true },
  price: { type: Number, required: true, min: 1 },
  base: ingredient,
  sauce: ingredient,
  cheese: ingredient,
  vegetables: [ingredient],
});

export const Pizza = mongoose.model('Pizza', pizzaSchema);
