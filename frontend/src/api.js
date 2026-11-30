const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:3001/api";

// CHECK HEALTH API
export async function checkHealth() {
  const res = await fetch(`${API_URL}/v1/health`);
  return res.json();
}


export async function getProducts() {
  const res = await fetch(`${API_URL}/product`);
  return res.json();
}

export async function createProduct(product) {
  const res = await fetch(`${API_URL}/product`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(product),
  });
  return res.json();
}

export async function updateProduct(id, product) {
  const res = await fetch(`${API_URL}/product/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(product),
  });
  if (res.status === 404) {
    const err = await res.json();
    throw new Error(err.message);
  }
  return res.json();
}

export async function deleteProduct(id) {
  const res = await fetch(`${API_URL}/product/${id}`, {
    method: "DELETE",
  });
  return res.json();
}

// STOPS API
export async function getStops() {
  const res = await fetch(`${API_URL}/stop`);
  return handleResponse(res);
}

export async function getStop(id) {
  const res = await fetch(`${API_URL}/stop/${id}`);
  return handleResponse(res);
}

async function handleResponse(res){
    if (!res.ok) {
        let message = `Błąd serwera: ${res.status}`;
        try {
          const err = await res.json();
          if (err.message) message = err.message;
        } catch {}
            throw new Error(message);
          }
          return res.json();
        }