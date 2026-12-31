import mongoose from 'mongoose';

export async function connectDb(uri) {
  await mongoose.connect(uri);
  // Unique indexes must exist before the first registration.
  await Promise.all(Object.values(mongoose.models).map((model) => model.init()));
}

export const disconnectDb = () => mongoose.disconnect();
