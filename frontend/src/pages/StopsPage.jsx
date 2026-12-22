import { useEffect, useState } from 'react'
import { getStops } from '../api/stops.js'
import StopCard from '../components/StopCard.jsx'
import styles from './StopsPage.module.css'

const PAGE_SIZE = 24

export default function StopsPage() {
  const [stops, setStops] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

const [limit, setLimit] = useState(PAGE_SIZE)

  useEffect(() => {
    getStops()
      .then(setStops)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  return (
    <main className={styles.page}>
      <h1 className={styles.title}>Przystanki</h1>

      {loading && <p className={styles.message}>Ładuję przystanki…</p>}

      {error && (
        <p className={`${styles.message} ${styles.error}`}>
          Nie udało się wczytać przystanków. ({error})
        </p>
      )}

      {!loading && !error && stops.length === 0 && (
        <div className={styles.empty}>
          <h2>Brak przystanków</h2>
          <p>W systemie nie ma jeszcze żadnego przystanku. Zajrzyj tu później.</p>
        </div>
      )}

      {stops.length > 0 && (
        <ul className={styles.grid}>
          {stops.map((stop) => (
            <li key={stop.id}>
              <StopCard stop={stop} />
            </li>
          ))}
        </ul>
      )}
    </main>
  );
}
