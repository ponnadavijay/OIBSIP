import * as inventoryService from './inventory.service.js';

export async function getInventory(_req, res) {
  res.json({ items: await inventoryService.listInventory() });
}

export async function patchItem(req, res) {
  res.json({ item: await inventoryService.updateItem(req.params.id, req.body) });
}
