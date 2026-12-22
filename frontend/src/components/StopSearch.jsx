import { STOP_PROPERTIES } from '../utils/stopSearch.js'
import styles from './StopSearch.module.css'

export default function StopSearch({ query, selected, onQueryChange, onToggle, onClear }) {
  const active = query !== '' || selected.length > 0

  return (
      <search className={styles.search}>
            <label className={styles.label} htmlFor="stop-query">Szukaj po nazwie</label>
            <input
              id="stop-query"
              type="search"
              className={styles.input}
              placeholder="np. Rynek"
              value={query}
              onChange={(e) => onQueryChange(e.target.value)}
              onKeyDown={(e) => e.key === 'Escape' && onQueryChange('')}
            />
            <fieldset className={styles.filters}>
              <legend className={styles.label}>Udogodnienia</legend>
              {STOP_PROPERTIES.map(({ key, label }) => (
                <label key={key} className={styles.filter}>
                  <input type="checkbox" checked={selected.includes(key)} onChange={() => onToggle(key)} />
                  {label}
                </label>
              ))}
            </fieldset>
            {active && (
              <button type="button" className={styles.button} onClick={onClear}>
                Wyczyść wyszukiwanie
              </button>
            )}
          </search>
  )

}
