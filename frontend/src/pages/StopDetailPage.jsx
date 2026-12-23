import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getStop } from '../api/stops.js'

export default function StopDetailPage() {
  const { id } = useParams()
  const [stop, setStop] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError(null)

    getStop(id)
      .then((data) => {
        if (!cancelled) setStop(data)
      })
      .catch((err) => {
        if (!cancelled) {
          setError(err?.message || 'Nie udało się pobrać danych przystanku.')
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [id])

  return (
    <main style={{ padding: 'var(--space-6) var(--space-4)' }}>
      <Link to="/stops">← Wszystkie przystanki</Link>

      {loading && <p>Ładowanie szczegółów przystanku…</p>}

      {error && (
        <div role="alert" style={{ color: 'red', marginTop: '1rem' }}>
          <h2>Błąd</h2>
          <p>Nie udało się wczytać przystanku lub taki przystanek nie istnieje. ({error})</p>
        </div>
      )}

      {!loading && !error && stop && (
        <article style={{ marginTop: '1rem' }}>
          <h1>{stop.name}</h1>

          {stop.image_url ? (
            <img
              src={stop.image_url}
              alt={stop.name}
              style={{ maxWidth: '100%', maxHeight: '400px', borderRadius: '8px', margin: '1rem 0' }}
            />
          ) : (
            <p>Brak zdjęcia przystanku.</p>
          )}

          <ul>
            <li>
              <strong>Dostępny dla osób z niepełnosprawnościami: </strong>{' '}
              {stop.wheelchair_accessible ? 'Tak' : 'Nie'}
            </li>
            <li>
              <strong>Wiata przystankowa:</strong>{' '}
              {stop.has_shelter ? 'Tak' : 'Nie'}
            </li>
            <li>
              <strong>Biletomat:</strong>{' '}
              {stop.has_ticket_machine ? 'Tak' : 'Nie'}
            </li>
          </ul>
        </article>
      )}
    </main>
  )
}
