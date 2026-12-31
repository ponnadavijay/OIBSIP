import { useCallback, useEffect, useState } from 'react';

/** Loads data on mount. `load` must be a stable function. */
export function useRequest(load) {
  const [state, setState] = useState({ data: null, error: null });

  const reload = useCallback(async () => {
    try {
      const data = await load();
      setState({ data, error: null });
    } catch (error) {
      setState((s) => ({ ...s, error: error.message }));
    }
  }, [load]);

  useEffect(() => {
    reload();
  }, [reload]);

  return { ...state, loading: !state.data && !state.error, reload };
}
