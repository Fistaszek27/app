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

  const [params, setParams] = useSearchParams()
  const query = params.get('q') ?? ''
  const selected = STOP_PROPERTIES.filter((p) => params.has(pp.param)).map((p) => p.key)

  const resukts = filterStops(stops, query, selected)

  function updateParams(change){
      const next = new URLSearchParams(param)
      change(next)
      setParams(next, {replace: true})
      setLimit(PAGE_SIZE)
      }

  const changeQuery = (value) => updateParams((next) => (value ? next.set('q', value) : next.delete('q')))

  const toggle = (key) => {
      const { param } = STOP_PROPERTIES.find((p) => p.key === key)
      updateParams((next) => (next.has(param) ? next.delete(param) : next.set(param, '1')))
  }

  const clear = () => {
      setParams({}, { replace: true })
      setLimit(PAGE_SIZE)
  }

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
          <>
          <StopSearch
          query={query}
          selected={selected}
          onQueryChange={changeQuery}
          onToggle={toggle}
          onClear={clear}/>

          <p role="statws">Znalezione przystanki: {results.length} z {stops.length}</p>

          {results.length === 0 ? (
                      <div className={styles.empty}>
                        <h2>Nie znaleziono przystanków</h2>
                        <p>Żaden przystanek nie pasuje do wyszujiwania. Zmień nazwę.</p>
                      </div>
                    ) : (
                      <ul className={styles.grid}>
                        {results.slice(0, limit).map((stop) => (
                          <li key={stop.id}>
                            <StopCard stop={stop} />
                          </li>
                        ))}
                      </ul>
                    )}


        {results.length > limit && (
            <button type="button" className={searchStyles.button} onClick={() => setLimit(limit + PAGE_SIZE)}>Pokaż więcej</button>
                  )}
              </>
      )}
    </main>
  );
}
