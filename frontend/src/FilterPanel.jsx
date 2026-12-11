export default function FilterPanel({ filters, setFilters, lookups, onApply, onReset }) {
  const set = (key) => (e) => setFilters({ ...filters, [key]: e.target.value });
  const { cuisines, venueTypes, mealPeriods, occasions, areas, users } = lookups;

  return (
    <section className="card">
      <h2>Filter report</h2>
      <div className="grid">
        <label>Score min <input type="number" step="0.1" min="0" max="10" value={filters.minScore} onChange={set("minScore")} /></label>
        <label>Score max <input type="number" step="0.1" min="0" max="10" value={filters.maxScore} onChange={set("maxScore")} /></label>
        <label>Price min
          <select value={filters.minPrice} onChange={set("minPrice")}>
            <option value="">Any</option>
            {[1, 2, 3, 4].map((p) => <option key={p} value={p}>{"$".repeat(p)}</option>)}
          </select>
        </label>
        <label>Price max
          <select value={filters.maxPrice} onChange={set("maxPrice")}>
            <option value="">Any</option>
            {[1, 2, 3, 4].map((p) => <option key={p} value={p}>{"$".repeat(p)}</option>)}
          </select>
        </label>
        <label>Visited from <input type="date" value={filters.from} onChange={set("from")} /></label>
        <label>Visited to <input type="date" value={filters.to} onChange={set("to")} /></label>
        <label>Venue type
          <select value={filters.typeId} onChange={set("typeId")}>
            <option value="">All</option>
            {venueTypes.map((t) => <option key={t.id} value={t.id}>{t.name}</option>)}
          </select>
        </label>
        <label>Cuisine
          <select value={filters.cuisineId} onChange={set("cuisineId")}>
            <option value="">All</option>
            {cuisines.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
        </label>
        <label>Area
          <select value={filters.area} onChange={set("area")}>
            <option value="">All</option>
            {areas.map((a) => <option key={a} value={a}>{a}</option>)}
          </select>
        </label>
        <label>Meal
          <select value={filters.mealPeriodId} onChange={set("mealPeriodId")}>
            <option value="">All</option>
            {mealPeriods.map((m) => <option key={m.id} value={m.id}>{m.name}</option>)}
          </select>
        </label>
        <label>Occasion
          <select value={filters.occasionId} onChange={set("occasionId")}>
            <option value="">All</option>
            {occasions.map((o) => <option key={o.id} value={o.id}>{o.name}</option>)}
          </select>
        </label>
        <label>Accepts Dining Dollars
          <select value={filters.diningDollars} onChange={set("diningDollars")}>
            <option value="">Any</option>
            <option value="true">Yes</option>
            <option value="false">No</option>
          </select>
        </label>
        <label>User
          <select value={filters.userId} onChange={set("userId")}>
            <option value="">All</option>
            {users.map((u) => <option key={u.id} value={u.id}>{u.name}</option>)}
          </select>
        </label>
      </div>
      <div className="actions">
        <button onClick={onApply}>Apply filters</button>
        <button className="secondary" onClick={onReset}>Reset</button>
      </div>
    </section>
  );
}
