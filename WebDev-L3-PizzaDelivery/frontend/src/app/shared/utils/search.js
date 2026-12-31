import { useSearchParams } from 'react-router-dom';

/** Returns a test for the toolbar's search text: every word must appear in one of the values. */
export function useSearchFilter() {
  const [params] = useSearchParams();
  const words = (params.get('q') ?? '').toLowerCase().split(/\s+/).filter(Boolean);
  return (...values) => {
    const text = values.join(' ').toLowerCase();
    return words.every((word) => text.includes(word));
  };
}
