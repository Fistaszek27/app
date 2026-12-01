import { useState, useEffect } from "react";
import { checkHealth } from '../api';
function HealthPage() {
   const [apiValue, setApiValue] = useState('');

  useEffect(() => {
    checkHealth().then((data) => {
      if (data && data.status) {
        setApiValue(data.status);
      } else {
        setApiValue('error');
      }
    });
  }, []);

  return (
    <div>
      <p>Status: {apiValue.toUpperCase()}</p>
    </div>
  );
}
export default HealthPage;
