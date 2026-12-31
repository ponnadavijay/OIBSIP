# Slice Street: pizza delivery

A full-stack pizza ordering site. Customers order from the menu or build their own pizza, pay, and watch the order move from the kitchen to delivery. Admins manage orders and stock.

**Stack:** React, Node.js, Express, MongoDB, Razorpay (test mode), Socket.IO

| Menu | Pizza builder |
| --- | --- |
| ![Menu](screenshots/menu.png) | ![Pizza builder](screenshots/builder.png) |
| **Admin orders** | **Admin inventory** |
| ![Admin orders](screenshots/admin-orders.png) | ![Admin inventory](screenshots/admin-inventory.png) |

More: [checkout](screenshots/checkout.png), [order status on a phone](screenshots/order-status-mobile.png)

## Features

**Customer**
- Registration with email verification, JWT login, and password reset by email
- Menu of ready-made pizzas
- Builder: 5 bases, 5 sauces, cheese, and any number of vegetables
- Order summary, then Razorpay checkout
- Live order status: Order Received, In Kitchen, Sent to Delivery

**Admin**
- Separate login at `/admin/login`; registration can never create an admin
- Order board with status updates that reach the customer immediately
- Stock for every base, sauce, cheese and vegetable, reduced by each paid order
- Manual stock and alert-level changes
- Scheduled low-stock email, using node-cron

## Run it

You need Node.js 20.19 or newer. Use two terminals.

**1. Backend** (http://localhost:5050)

```bash
cd backend
npm install
npm run dev:memory
```

`dev:memory` uses a temporary database, so MongoDB is not required. The first run downloads it. Data is lost when the server stops. The admin login is `admin@example.com` / `admin-demo-1`.

**2. Frontend** (http://localhost:5173)

```bash
cd frontend
npm install
npm run dev
```

Without SMTP settings, emails are printed in the backend terminal. Open the verification link from there. Without Razorpay keys, checkout shows a demo payment screen.

### With a real database, payments and email

1. Copy `backend/.env.example` to `backend/.env`.
2. Fill in `MONGO_URI`, `JWT_SECRET` and `ADMIN_PASSWORD`.
3. Add Razorpay **test** keys and SMTP details to turn on real checkout and email.
4. Run `npm run seed` once, then `npm run dev`.

## Tests

```bash
cd backend
npm test
```

## Structure

```text
backend/src/
  config/               environment and database connection
  app/
    routes.js           all API routes
    features/           auth, menu, inventory, orders, payments
                        (model, service, controller, routes)
    jobs/               scheduled low-stock check
    shared/             middleware, email, live updates, helpers
  seed/                 starting menu, stock and admin account
frontend/src/
  styles/global.css     global styles
  app/
    routes/             route table, paths, role guard
    features/           auth, menu, builder, checkout, orders, admin
    shared/             API client, shared components, formatting
```

## How payment stays honest

The server works out the price; the browser never sends it. An order counts as paid only after the server checks Razorpay's signature, and stock is reduced at that point.
