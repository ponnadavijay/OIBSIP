import { User } from '../app/features/auth/user.model.js';
import { InventoryItem } from '../app/features/inventory/inventory.model.js';
import { Pizza } from '../app/features/menu/pizza.model.js';
import { ingredients, pizzas } from './data.js';

/** Safe to run again: it adds what is missing and never resets stock or passwords. */
export async function seedDatabase({ adminEmail, adminPassword }) {
  for (const item of ingredients) {
    await InventoryItem.updateOne(
      { name: item.name },
      { $setOnInsert: { ...item, stock: 100, threshold: 20 } },
      { upsert: true },
    );
  }

  const ids = new Map((await InventoryItem.find()).map((i) => [i.name, i._id]));
  for (const [name, description, price, base, sauce, cheese, vegetables] of pizzas) {
    await Pizza.updateOne(
      { name },
      {
        $setOnInsert: {
          description,
          price,
          base: ids.get(base),
          sauce: ids.get(sauce),
          cheese: ids.get(cheese),
          vegetables: vegetables.map((v) => ids.get(v)),
        },
      },
      { upsert: true },
    );
  }

  if (!(await User.exists({ email: adminEmail }))) {
    const admin = new User({ name: 'Store admin', email: adminEmail, role: 'admin', isVerified: true });
    await admin.setPassword(adminPassword);
    await admin.save();
  }
}
