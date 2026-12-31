import farmStand from '../../../assets/photos/farm-stand.webp';
import garlicMushroom from '../../../assets/photos/garlic-mushroom.webp';
import greenRoom from '../../../assets/photos/green-room.webp';
import margherita from '../../../assets/photos/margherita.webp';
import paneerSmokehouse from '../../../assets/photos/paneer-smokehouse.webp';
import redAlert from '../../../assets/photos/red-alert.webp';
import { PizzaArt } from './PizzaArt.jsx';

const PHOTOS = {
  Margherita: margherita,
  'Farm Stand': farmStand,
  'Garlic Mushroom': garlicMushroom,
  'Green Room': greenRoom,
  'Paneer Smokehouse': paneerSmokehouse,
  'Red Alert': redAlert,
};

/** A photo for menu pizzas. Custom pizzas are drawn from their ingredients. */
export function PizzaPicture({ name, ...parts }) {
  return (
    <div className="picture">{PHOTOS[name] ? <img src={PHOTOS[name]} alt="" loading="lazy" /> : <PizzaArt {...parts} />}</div>
  );
}
