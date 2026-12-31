const KEY = 'slice-street-draft';

/** The pizza being ordered, kept for this tab so a refresh does not lose it. */
export const saveDraft = (draft) => sessionStorage.setItem(KEY, JSON.stringify(draft));
export const clearDraft = () => sessionStorage.removeItem(KEY);
export const readDraft = () => JSON.parse(sessionStorage.getItem(KEY) ?? 'null');

export function toOrderBody({ kind, pizza }, details) {
  if (kind === 'menu') return { kind, pizzaId: pizza.id, ...details };
  return {
    kind,
    baseId: pizza.base.id,
    sauceId: pizza.sauce.id,
    cheeseId: pizza.cheese.id,
    vegetableIds: pizza.vegetables.map((v) => v.id),
    ...details,
  };
}
