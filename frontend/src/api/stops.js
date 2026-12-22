import { request } from "./client.js";

const USE_MOCK_STOPS = false;

const MOCK_STOPS = [
  { id: 1, name: "Rynek", image_url: "/images/stops/rynek.jpg" },
  { id: 2, name: "Dworzec", image_url: "/images/stops/dworzec.jpg" },
  { id: 3, name: "Bez zdjęcia", image_url: null },
];

export async function getStops() {
  if (USE_MOCK_STOPS) return MOCK_STOPS;
  return request("/v1/stops");
}

export async function getStop(id) {
  if (USE_MOCK_STOPS) {
    const stop = MOCK_STOPS.find((s) => s.id === Number(id));
    if (!stop) throw new Error("Nie znaleziono przystanku");
    return stop;
  }
  return request(`/v1/stops/${id}`);
}
