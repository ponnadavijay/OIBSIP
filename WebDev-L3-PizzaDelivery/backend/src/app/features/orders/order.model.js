import mongoose from 'mongoose';

/** Stages an admin moves a paid order through, in sequence. */
export const KITCHEN_STATUSES = ['Order Received', 'In Kitchen', 'Sent to Delivery'];

const ref = { type: mongoose.Schema.Types.ObjectId, ref: 'InventoryItem', required: true };
// Names are copied so old orders still read correctly if the menu changes.
const part = new mongoose.Schema({ item: ref, name: String, color: String, shape: String }, { _id: false });

const lineSchema = new mongoose.Schema(
  {
    pizzaName: { type: String, required: true },
    base: { type: part, required: true },
    sauce: { type: part, required: true },
    cheese: { type: part, required: true },
    vegetables: [part],
    price: { type: Number, required: true, min: 1 },
    quantity: { type: Number, required: true, min: 1 },
  },
  { _id: false },
);

const orderSchema = new mongoose.Schema(
  {
    user: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true, index: true },
    items: [lineSchema],
    total: { type: Number, required: true, min: 1 },
    address: { type: String, required: true },
    phone: { type: String, required: true },
    status: {
      type: String,
      enum: ['Awaiting Payment', ...KITCHEN_STATUSES, 'Cancelled'],
      default: 'Awaiting Payment',
    },
    paymentStatus: { type: String, enum: ['pending', 'paid', 'refund_due'], default: 'pending' },
    razorpayOrderId: { type: String, index: true },
    razorpayPaymentId: String,
  },
  { timestamps: true },
);

export const Order = mongoose.model('Order', orderSchema);
