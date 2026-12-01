import { Routes, Route } from 'react-router-dom';
import HealthPage from './pages/HealthPage.jsx';
import StopsPage from './pages/StopsPage.jsx';
import StopDetailPage from './pages/StopDetailPage.jsx';

export default function App() {
  return (
    <Routes>
      <Route path="/health" element={<HealthPage />} />
      <Route path="/stops" element={<StopsPage />} />
      <Route path="/stops/:id" element={<StopDetailPage />} />
    </Routes>
  );
}