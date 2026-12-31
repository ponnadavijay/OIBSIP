import { Outlet } from 'react-router-dom';
import { useAuth } from '../../features/auth/AuthContext.jsx';
import { Sidebar } from './Sidebar.jsx';
import { Toolbar } from './Toolbar.jsx';

/** Sidebar, toolbar and page. Account pages are shown without the bars. */
export function Layout() {
  const { user } = useAuth();
  if (!user) {
    return (
      <main className="outside">
        <Outlet />
      </main>
    );
  }
  return (
    <div className="shell">
      <Sidebar />
      <div className="shell__main">
        <Toolbar />
        <main className="page">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
