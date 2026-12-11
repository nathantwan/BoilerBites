const BASE = "http://localhost:8080/api";

async function request(path, options = {}) {
  const res = await fetch(BASE + path, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || res.statusText);
  }
  return res.status === 204 ? null : res.json();
}

// dropdown data, loaded from the database through the API
export const getCuisines = () => request("/cuisines");
export const getVenueTypes = () => request("/venue-types");
export const getMealPeriods = () => request("/meal-periods");
export const getAreas = () => request("/areas");
export const getOccasions = () => request("/occasions");
export const getUsers = () => request("/users");
export const getVenues = () => request("/venues");

// Occasion-based discovery
export function getDiscover(params) {
  const q = new URLSearchParams();
  Object.entries(params).forEach(([k, v]) => {
    if (v !== "" && v !== null && v !== undefined) q.append(k, v);
  });
  return request("/discover?" + q.toString());
}

// Requirement 2: report
export function getReport(filters) {
  const params = new URLSearchParams();
  Object.entries(filters).forEach(([k, v]) => {
    if (v !== "" && v !== null && v !== undefined) params.append(k, v);
  });
  return request("/reviews?" + params.toString());
}

// Requirement 1: insert / update / delete
export const createReview = (body) =>
  request("/reviews", { method: "POST", body: JSON.stringify(body) });
export const updateReview = (id, body) =>
  request(`/reviews/${id}`, { method: "PUT", body: JSON.stringify(body) });
export const deleteReview = (id) => request(`/reviews/${id}`, { method: "DELETE" });
