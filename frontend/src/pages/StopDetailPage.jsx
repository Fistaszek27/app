import { useParams, Link } from 'react-router-dom'

export default function StopDetailPage() {
  const { id } = useParams()
  return (
    <main style={{ padding: 'var(--space-6) var(--space-4)' }}>
      <Link to="/stops">← Wszystkie przystanki</Link>
      <h1>Przystanek #{id}</h1>
    </main>
  )
}