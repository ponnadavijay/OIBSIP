export const Loading = () => (
  <p className="loading" role="status">
    Loading…
  </p>
);

export function Notice({ tone = 'info', children }) {
  if (!children) return null;
  return (
    <p className={`notice notice--${tone}`} role={tone === 'error' ? 'alert' : 'status'}>
      {children}
    </p>
  );
}
