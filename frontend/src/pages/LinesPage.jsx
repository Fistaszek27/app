import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getLines } from '../api/lines.js'

function getContrastTextColor(hexColor) {
  if (!hexColor || !hexColor.startsWith('#') || hexColor.length !== 7) return '#ffffff'
  const r = parseInt(hexColor.slice(1, 3), 16)
  const g = parseInt(hexColor.slice(3, 5), 16)
  const b = parseInt(hexColor.slice(5, 7), 16)
  const brightness = (r * 299 + g * 587 + b * 114) / 1000
  return brightness > 155 ? '#111827' : '#ffffff'
}

export default function LinesPage() {
  const [lines, setLines] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    let cancelled = false

    getLines()
      .then((data) => {
        if (!cancelled) setLines(data)
      })
      .catch((err) => {
        if (!cancelled) setError(err?.message ?? 'Nie udało się pobrać listy linii.')
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [])

  return (
    <main style={{ padding: '2rem 1rem', maxWidth: '900px', margin: '0 auto' }}>
      <h1>Linie komunikacyjne</h1>
      <p style={{ color: '#4b5563', marginBottom: '1.5rem' }}>
        Przegląd wszystkich dostępnych linii wraz z ich oznaczeniem, typem oraz kolorem.
      </p>

      {loading && <p>Ładowanie linii…</p>}

      {error && (
        <div role="alert" style={{ color: '#b91c1c', padding: '1rem', border: '1px solid #fca5a5', borderRadius: '8px' }}>
          <strong>Błąd:</strong> {error}
        </div>
      )}

      {!loading && !error && lines.length === 0 && (
        <p>Brak dostępnych linii w systemie.</p>
      )}

      {!loading && !error && lines.length > 0 && (
        <ul style={{ listStyle: 'none', padding: 0, display: 'grid', gap: '1rem' }}>
          {lines.map((line) => {
            const bgColor = line.color || '#4F46E5'
            const textColor = getContrastTextColor(bgColor)

            return (
              <li key={line.id}>
                <Link
                  to={`/lines/${line.id}`}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: '1rem',
                    padding: '1rem',
                    border: '1px solid #e5e7eb',
                    borderLeft: `8px solid ${bgColor}`,
                    borderRadius: '8px',
                    backgroundColor: '#ffffff',
                    textDecoration: 'none',
                    color: 'inherit',
                  }}
                >
                  <span
                    aria-label={`Numer linii ${line.number}`}
                    style={{
                      display: 'inline-flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      minWidth: '3.25rem',
                      height: '3.25rem',
                      padding: '0 0.75rem',
                      borderRadius: '8px',
                      backgroundColor: bgColor,
                      color: textColor,
                      fontWeight: 'bold',
                      fontSize: '1.25rem',
                    }}
                  >
                    {line.number}
                  </span>

                  <div style={{ flex: 1 }}>
                    <h2 style={{ margin: 0, fontSize: '1.2rem' }}>{line.name}</h2>
                    <p style={{ margin: '0.25rem 0 0', color: '#374151' }}>
                      <strong>Typ:</strong> {line.type}
                    </p>
                  </div>

                  <div style={{ textAlign: 'right', fontSize: '0.875rem', color: '#4b5563' }}>
                    <span
                      style={{
                        display: 'inline-block',
                        width: '12px',
                        height: '12px',
                        borderRadius: '50%',
                        backgroundColor: bgColor,
                        marginRight: '6px',
                        verticalAlign: 'middle',
                      }}
                    />
                    <code>{bgColor}</code>
                  </div>
                </Link>
              </li>
            )
          })}
        </ul>
      )}
    </main>
  )
}
