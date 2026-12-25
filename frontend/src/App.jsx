import { Routes, Route, BrowserRouter } from 'react-router-dom';
import HealthPage from './pages/HealthPage.jsx';
import StopsPage from './pages/StopsPage.jsx';
import StopDetailPage from './pages/StopDetailPage.jsx';
import LinesPage from './pages/LinesPage.jsx';
import LineDetailPage from './pages/LineDetailPage.jsx';

function PL(){

  return(

    <h1>ldsad</h1>

  );

}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<PL />} />
        <Route path="/health" element={<HealthPage />} />
        <Route path="/stops" element={<StopsPage />} />
        <Route path="/stops/:id" element={<StopDetailPage />} />
        <Route path="/lines" element={<LinesPage />} />
        <Route path="/lines/:id" element={<LineDetailPage />} />
      </Routes>
    </BrowserRouter>
   
  );
}