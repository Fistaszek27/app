import { Link } from 'react-router-dom'
import { STOP_PROPERTIES } from '../utils/stopSearch.js'
import styles from './StopCard.module.css'
import tagStyles from './StopSearch.module.css'

export default function StopCard({ stop }) {
  return (
    <Link to={`/stops/${stop.id}`} className={styles.card}>
      {stop.image_url ? (
        <img
          src={stop.image_url}
          alt={stop.name}
          loading="lazy"
          className={styles.image}
        />
      ) : (
        <div className={styles.placeholder} aria-hidden="true">
          {stop.name?.charAt(0)}
        </div>
      )}
      <h2 className={styles.name}>{stop.name}</h2>
      <ul className={tagStyles.tags}>
        {STOP_PROPERTIES.filter(({ key }) => stop[key]).map(({ key, label }) => (
          <li key={key}>{label}</li>
        ))}
      </ul>
    </Link>
  )
}