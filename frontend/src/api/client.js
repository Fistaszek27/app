export const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:3001/api";

async function handleResponse(res) {
  if (!res.ok) {
    let message = `Błąd serwera: ${res.status}`;
    try {
      const err = await res.json();
      if (err.message) message = err.message;
    } catch {}
    throw new Error(message);
  }
  if (res.status === 204) return null;
  return res.json();
}

export async function request(path, { method = "GET", body } = {}) {
  const res = await fetch(`${API_URL}${path}`, {
    method,
    headers: body ? { "Content-Type": "application/json" } : undefined,
    body: body ? JSON.stringify(body) : undefined,
  });
  return handleResponse(res);
}