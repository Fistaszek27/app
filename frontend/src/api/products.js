import { request } from "./client.js";

export function getProducts() {
  return request("/product");
}

export function createProduct(product) {
  return request("/product", { method: "POST", body: product });
}

export function updateProduct(id, product) {
  return request(`/product/${id}`, { method: "PUT", body: product });
}

export function deleteProduct(id) {
  return request(`/product/${id}`, { method: "DELETE" });
}