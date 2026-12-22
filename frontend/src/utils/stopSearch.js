export const STOP_PROPERTIES = [
  { key: "wheelchair_accessible", param: "wheelchair", label: "Dostępny dla wózków" },
  { key: "has_shelter", param: "shelter", label: "Wiata" },
  { key: "has_ticket_machine", param: "tickets", label: "Biletomat" },
];

function normalise(text){
    return text
    .toLowerCase()
    .normalise("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .replace(/ł/g, "l")
    .trim();
}

export function filterStops(stops, query, selected) {
  const needle = normalize(query);
  return stops.filter(
    (stop) =>
      normalize(stop.name).includes(needle) &&
      selected.every((key) => stop[key] === true),
  );
