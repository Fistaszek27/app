import { request } from "./client.js";

export async function getLines() {
  return request("/v1/lines");
}

export async function getLine(id) {
  return request(`/v1/lines/${id}`);
}
