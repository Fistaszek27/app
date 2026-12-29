import { Link } from 'react-router-dom'
import { STOP_PROPERTIES } from '../utils/stopSearch.js'
import styles from './StopCard.module.css'
import tagStyles from './StopSearch.module.css'

const LIGHT_LINE_COLORS = ['#91F5AD', '#6DD4B1', '#49B3B4']

function getTextColor(bgColor) {
  if (!bgColor) return '#FFFFFF'
  return LIGHT_LINE_COLORS.includes(bgColor.toUpperCase()) ? '#1A1A1A' : '#FFFFFF'
}

export default function StopCard({ stop }) {
  return (
      {stop.image_url ? (
    <article className={styles.card}>
      <Link to={`/stops/${stop.id}`} className={styles.stopLink}>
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
      </Link>

      {stop.lines && stop.lines.length > 0 && (
        <div className={styles.lines}>
          {stop.lines.map((line) => (
            <Link
              key={line.id}
              to={`/lines/${line.id}`}
              className={styles.lineBadge}
              style={{
                backgroundColor: line.color,
                color: getTextColor(line.color),
              }}
            >
              {line.number}
            </Link>
          ))}
        </div>
      )}

      <ul className={tagStyles.tags}>
        {STOP_PROPERTIES.filter(({ key }) => stop[key]).map(({ key, label }) => (
          <li key={key}>{label}</li>
        ))}
      </ul>
    </article>
  )
}

