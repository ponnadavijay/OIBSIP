import mongoose from 'mongoose';

export const CATEGORIES = ['base', 'sauce', 'cheese', 'vegetable'];

const inventorySchema = new mongoose.Schema(
  {
    name: { type: String, required: true, unique: true },
    category: { type: String, enum: CATEGORIES, required: true },
    price: { type: Number, required: true, min: 0 },
    stock: { type: Number, required: true, min: 0 },
    threshold: { type: Number, required: true, min: 0, default: 20 },
    // Set once an alert is emailed, cleared when the item is restocked.
    alertSent: { type: Boolean, default: false },
    // Used by the pizza illustration in the frontend.
    color: { type: String, required: true },
    shape: { type: String, enum: ['disc', 'ring', 'strip', 'leaf'], default: 'disc' },
  },
  { timestamps: true },
);

export const InventoryItem = mongoose.model('InventoryItem', inventorySchema);
