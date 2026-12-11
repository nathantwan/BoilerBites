import { useState } from "react";
import * as api from "./api";

export default function Discover({ occasions, areas }) {
  const [occasionId, setOccasionId] = useState("");
  const [maxPrice, setMaxPrice] = useState("");
  const [area, setArea] = useState("");
  const [diningDollars, setDiningDollars] = useState("");
  const [results, setResults] = useState(null);
  const [error, setError] = useState("");

  async function find() {
    if (!occasionId) {
      setError("Pick an occasion first.");
      return;
    }
    try {
      setResults(await api.getDiscover({ occasionId, maxPrice, area, diningDollars }));
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <section className="card">
      <h2>Discover by occasion</h2>
      <div className="grid">
        <label>Occasion
          <select value={occasionId} onChange={(e) => setOccasionId(e.target.value)}>
            <option value="">Select occasion</option>
            {occasions.map((o) => <option key={o.id} value={o.id}>{o.name}</option>)}
          </select>
        </label>
        <label>Max price
          <select value={maxPrice} onChange={(e) => setMaxPrice(e.target.value)}>
            <option value="">Any</option>
            {[1, 2, 3, 4].map((p) => <option key={p} value={p}>{"$".repeat(p)}</option>)}
          </select>
        </label>
        <label>Area
          <select value={area} onChange={(e) => setArea(e.target.value)}>
            <option value="">Anywhere</option>
            {areas.map((a) => <option key={a} value={a}>{a}</option>)}
          </select>
        </label>
        <label>Accepts Dining Dollars
          <select value={diningDollars} onChange={(e) => setDiningDollars(e.target.value)}>
            <option value="">Any</option>
            <option value="true">Yes</option>
            <option value="false">No</option>
          </select>
        </label>
      </div>
      <div className="actions">
        <button onClick={find}>Find spots</button>
      </div>
      {error && <p className="error">{error}</p>}
      {results && (
        <div className="scroll" style={{ marginTop: 12 }}>
          <table>
            <thead>
              <tr>
                <th>#</th><th>Venue</th><th>Type</th><th>Cuisine</th><th>Area</th>
                <th>Price</th><th>Dining $</th><th>Avg score</th><th>Reviews</th>
              </tr>
            </thead>
            <tbody>
              {results.map((r, i) => (
                <tr key={r.venueId}>
                  <td>{i + 1}</td>
                  <td>{r.venueName}</td>
                  <td>{r.venueType}</td>
                  <td>{r.cuisine}</td>
                  <td>{r.area}</td>
                  <td>{"$".repeat(r.priceLevel)}</td>
                  <td>{r.acceptsDiningDollars ? "Yes" : "No"}</td>
                  <td>{r.avgScore.toFixed(2)}</td>
                  <td>{r.reviewCount}</td>
                </tr>
              ))}
              {results.length === 0 && (
                <tr><td colSpan={9}>No venues have reviews for that occasion with those filters.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
