import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { getLine } from '../api/lines.js'

function getContrastTextColor(hexColor) {
  if (!hexColor || !hexColor.startsWith('#') || hexColor.length !== 7) return '#ffffff'
  const r = parseInt(hexColor.slice(1, 3), 16)
  const g = parseInt(hexColor.slice(3, 5), 16)
  const b = parseInt(hexColor.slice(5, 7), 16)
  const brightness = (r * 299 + g * 587 + b * 114) / 1000
  return brightness > 155 ? '#111827' : '#ffffff'
}

export default function LineDetailPage() {
  const { id } = useParams()
  const [line, setLine] = useState(null)
  const [selectedRouteIndex, setSelectedRouteIndex] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    setError(null)
    setSelectedRouteIndex(0)

    getLine(id)
      .then((data) => {
        if (!cancelled) setLine(data)
      })
      .catch((err) => {
        if (!cancelled) setError(err?.message ?? 'Nie udało się pobrać szczegółów linii.')
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [id])

  const routes = line?.routes ?? []
  const activeRoute = routes[selectedRouteIndex] ?? null
  const orderedStops = activeRoute?.stops
    ? [...activeRoute.stops].sort((a, b) => (a.order ?? 0) - (b.order ?? 0))
    : []

  const bgColor = line?.color || '#4F46E5'
  const textColor = getContrastTextColor(bgColor)

  return (
    <main style={{ padding: '2rem 1rem', maxWidth: '800px', margin: '0 auto' }}>
      <Link to="/lines">← Wszystkie linie</Link>

      {loading && <p style={{ marginTop: '1rem' }}>Ładowanie szczegółów linii…</p>}

      {error && (
        <div role="alert" style={{ color: '#b91c1c', marginTop: '1rem', padding: '1rem', border: '1px solid #fca5a5', borderRadius: '8px' }}>
          <h2>Błąd</h2>
          <p>{error}</p>
        </div>
      )}

      {!loading && !error && line && (
        <article style={{ marginTop: '1.5rem' }}>
          {/* Podstawowe informacje o linii */}
          <header
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: '1rem',
              padding: '1.25rem',
              borderRadius: '10px',
              border: '1px solid #e5e7eb',
              borderLeft: `10px solid ${bgColor}`,
              backgroundColor: '#ffffff',
            }}
          >
            <span
              style={{
                display: 'inline-flex',
                alignItems: 'center',
                justifyContent: 'center',
                minWidth: '3.5rem',
                height: '3.5rem',
                padding: '0 0.75rem',
                borderRadius: '8px',
                backgroundColor: bgColor,
                color: textColor,
                fontWeight: 'bold',
                fontSize: '1.4rem',
              }}
            >
              {line.number}
            </span>

            <div>
              <h1 style={{ margin: 0, fontSize: '1.5rem' }}>{line.name}</h1>
              <p style={{ margin: '0.25rem 0 0', color: '#4b5563' }}>
                <strong>Typ:</strong> {line.type} &nbsp;|&nbsp; <strong>Kolor:</strong> <code>{bgColor}</code>
              </p>
            </div>
          </header>

          {/* Wybór kierunku */}
          <section style={{ marginTop: '2rem' }}>
            <h2>Kierunki i trasa przejazdu</h2>

            {routes.length === 0 ? (
              <p style={{ color: '#6b7280' }}>Brak zdefiniowanych kierunków dla tej linii.</p>
            ) : (
              <>
                <div role="tablist" aria-label="Kierunki linii" style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem', flexWrap: 'wrap' }}>
                  {routes.map((route, idx) => {
                    const isSelected = idx === selectedRouteIndex
                    const label =
                      route.direction === 'outbound'
                        ? 'Kierunek: Outbound (tam)'
                        : route.direction === 'inbound'
                        ? 'Kierunek: Inbound (powrót)'
                        : `Kierunek: ${route.direction}`

                    return (
                      <button
                        key={route.id ?? idx}
                        type="button"
                        role="tab"
                        aria-selected={isSelected}
                        onClick={() => setSelectedRouteIndex(idx)}
                        style={{
                          padding: '0.6rem 1rem',
                          borderRadius: '8px',
                          border: isSelected ? `2px solid ${bgColor}` : '1px solid #d1d5db',
                          backgroundColor: isSelected ? bgColor : '#f9fafb',
                          color: isSelected ? textColor : '#111827',
                          fontWeight: isSelected ? 'bold' : 'normal',
                          cursor: 'pointer',
                        }}
                      >
                        {label}
                      </button>
                    )
                  })}
                </div>

                {/* Lista przystanków w kolejności */}
                {orderedStops.length === 0 ? (
                  <p style={{ color: '#6b7280' }}>Brak przypisanych przystanków dla tego kierunku.</p>
                ) : (
                  <ol style={{ paddingLeft: '1.5rem', display: 'grid', gap: '0.75rem' }}>
                    {orderedStops.map((stop, index) => (
                      <li
                        key={`${stop.id}-${index}`}
                        style={{
                          padding: '0.75rem 1rem',
                          border: '1px solid #e5e7eb',
                          borderRadius: '8px',
                          backgroundColor: '#ffffff',
                        }}
                      >
                        <Link
                          to={`/stops/${stop.id}`}
                          style={{ fontWeight: '600', textDecoration: 'none', color: '#1d4ed8' }}
                        >
                          {stop.name}
                        </Link>
                      </li>
                    ))}
                  </ol>
                )}
              </>
            )}
          </section>
        </article>
      )}
    </main>
  )
}
