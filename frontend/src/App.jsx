import { useEffect, useState } from "react";
import * as api from "./api";
import FilterPanel from "./FilterPanel";
import ReviewForm from "./ReviewForm";
import Discover from "./Discover";
import ReviewTable from "./ReviewTable";
import "./App.css";

const EMPTY_FILTERS = {
  minScore: "", maxScore: "", minPrice: "", maxPrice: "",
  from: "", to: "", typeId: "", cuisineId: "", area: "",
  mealPeriodId: "", diningDollars: "", userId: "", occasionId: "",
};

export default function App() {
  const [lookups, setLookups] = useState({
    cuisines: [], venueTypes: [], mealPeriods: [], occasions: [], areas: [], users: [], venues: [],
  });

  const [filters, setFilters] = useState(EMPTY_FILTERS); // what is typed
  const [applied, setApplied] = useState(EMPTY_FILTERS); // what the report uses
  const [report, setReport] = useState({ rows: [], stats: null });
  const [editing, setEditing] = useState(null);
  const [reload, setReload] = useState(0);
  const [error, setError] = useState("");

  // Dropdown data comes from the database on page load (nothing hard-coded).
  useEffect(() => {
    Promise.all([
      api.getCuisines(), api.getVenueTypes(), api.getMealPeriods(), api.getOccasions(),
      api.getAreas(), api.getUsers(), api.getVenues(),
    ])
      .then(([cuisines, venueTypes, mealPeriods, occasions, areas, users, venues]) =>
        setLookups({ cuisines, venueTypes, mealPeriods, occasions, areas, users, venues }))
      .catch((e) => setError(e.message));
  }, []);

  // Re-run the report when filters are applied or data changes.
  useEffect(() => {
    api.getReport(applied)
      .then((r) => { setReport(r); setError(""); })
      .catch((e) => setError(e.message));
  }, [applied, reload]);

  async function save(data) {
    if (editing) await api.updateReview(editing.reviewId, data);
    else await api.createReview(data);
    setEditing(null);
    setReload((n) => n + 1);
  }

  async function remove(row) {
    if (!window.confirm(`Delete ${row.username}'s review of ${row.venueName}?`)) return;
    try {
      await api.deleteReview(row.reviewId);
      if (editing && editing.reviewId === row.reviewId) setEditing(null);
      setReload((n) => n + 1);
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <main className="App">
      <header className="banner">
        <h1>Boiler Bites</h1>
        <p>Rate and find food around Purdue: dining courts, campus spots, and West Lafayette restaurants.</p>
      </header>
      {error && <p className="error">{error}</p>}

      <Discover occasions={lookups.occasions} areas={lookups.areas} />

      <ReviewForm
        users={lookups.users}
        venues={lookups.venues}
        mealPeriods={lookups.mealPeriods}
        occasions={lookups.occasions}
        editing={editing}
        onSave={save}
        onCancel={() => setEditing(null)}
      />

      <FilterPanel
        filters={filters}
        setFilters={setFilters}
        lookups={lookups}
        onApply={() => setApplied(filters)}
        onReset={() => { setFilters(EMPTY_FILTERS); setApplied(EMPTY_FILTERS); }}
      />

      <ReviewTable rows={report.rows} stats={report.stats} onEdit={setEditing} onDelete={remove} />
    </main>
  );
}
