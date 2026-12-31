import { Icon } from '../../../shared/components/Icon.jsx';

export const StatTile = ({ icon, label, value, tone = '' }) => (
  <div className={`stat ${tone && `stat--${tone}`}`}>
    <Icon name={icon} />
    <div>
      <strong>{value}</strong>
      <span>{label}</span>
    </div>
  </div>
);
