export const paths = {
  menu: '/',
  builder: '/build',
  checkout: '/checkout',
  orders: '/orders',
  profile: '/profile',
  login: '/login',
  register: '/register',
  verifyEmail: '/verify-email',
  forgotPassword: '/forgot-password',
  resetPassword: '/reset-password',
  adminLogin: '/admin/login',
  adminOverview: '/admin',
  adminOrders: '/admin/orders',
  adminInventory: '/admin/inventory',
  adminProfile: '/admin/profile',
};

export const homeOf = (user) => (user.role === 'admin' ? paths.adminOverview : paths.menu);
