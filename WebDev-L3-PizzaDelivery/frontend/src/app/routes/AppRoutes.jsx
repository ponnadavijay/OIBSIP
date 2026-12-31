import { Navigate, Route, Routes } from 'react-router-dom';
import { InventoryPage } from '../features/admin/pages/InventoryPage.jsx';
import { OrdersAdminPage } from '../features/admin/pages/OrdersAdminPage.jsx';
import { OverviewPage } from '../features/admin/pages/OverviewPage.jsx';
import { ForgotPasswordPage } from '../features/auth/pages/ForgotPasswordPage.jsx';
import { LoginPage } from '../features/auth/pages/LoginPage.jsx';
import { RegisterPage } from '../features/auth/pages/RegisterPage.jsx';
import { ResetPasswordPage } from '../features/auth/pages/ResetPasswordPage.jsx';
import { VerifyEmailPage } from '../features/auth/pages/VerifyEmailPage.jsx';
import { BuilderPage } from '../features/builder/pages/BuilderPage.jsx';
import { CheckoutPage } from '../features/checkout/pages/CheckoutPage.jsx';
import { MenuPage } from '../features/menu/pages/MenuPage.jsx';
import { MyOrdersPage } from '../features/orders/pages/MyOrdersPage.jsx';
import { ProfilePage } from '../features/profile/pages/ProfilePage.jsx';
import { Layout } from '../shared/components/Layout.jsx';
import { paths } from './paths.js';
import { RequireRole } from './RequireRole.jsx';

export function AppRoutes() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path={paths.login} element={<LoginPage role="user" key="user" />} />
        <Route path={paths.adminLogin} element={<LoginPage role="admin" key="admin" />} />
        <Route path={paths.register} element={<RegisterPage />} />
        <Route path={paths.verifyEmail} element={<VerifyEmailPage />} />
        <Route path={paths.forgotPassword} element={<ForgotPasswordPage />} />
        <Route path={paths.resetPassword} element={<ResetPasswordPage />} />

        <Route element={<RequireRole role="user" />}>
          <Route path={paths.menu} element={<MenuPage />} />
          <Route path={paths.builder} element={<BuilderPage />} />
          <Route path={paths.checkout} element={<CheckoutPage />} />
          <Route path={paths.orders} element={<MyOrdersPage />} />
          <Route path={paths.profile} element={<ProfilePage />} />
        </Route>

        <Route element={<RequireRole role="admin" />}>
          <Route path={paths.adminOverview} element={<OverviewPage />} />
          <Route path={paths.adminOrders} element={<OrdersAdminPage />} />
          <Route path={paths.adminInventory} element={<InventoryPage />} />
          <Route path={paths.adminProfile} element={<ProfilePage />} />
        </Route>

        <Route path="*" element={<Navigate to={paths.menu} replace />} />
      </Route>
    </Routes>
  );
}
