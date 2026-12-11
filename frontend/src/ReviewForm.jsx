import { useEffect, useState } from "react";

const EMPTY = { userId: "", venueId: "", mealPeriodId: "", occasionId: "", score: "", visitDate: "", notes: "" };

export default function ReviewForm({ users, venues, mealPeriods, occasions, editing, onSave, onCancel }) {
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState("");

  useEffect(() => {
    setError("");
    if (editing) {
      setForm({
        userId: String(editing.userId),
        venueId: String(editing.venueId),
        mealPeriodId: String(editing.mealPeriodId),
        occasionId: String(editing.occasionId),
        score: String(editing.score),
        visitDate: editing.visitDate,
        notes: editing.notes ?? "",
      });
    } else {
      setForm(EMPTY);
    }
  }, [editing]);

  useEffect(() => {
    if (!editing) return undefined;
    function closeOnEscape(event) {
      if (event.key === "Escape") onCancel();
    }
    window.addEventListener("keydown", closeOnEscape);
    return () => window.removeEventListener("keydown", closeOnEscape);
  }, [editing, onCancel]);

  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    try {
      await onSave({
        userId: Number(form.userId),
        venueId: Number(form.venueId),
        mealPeriodId: Number(form.mealPeriodId),
        occasionId: Number(form.occasionId),
        score: Number(form.score),
        visitDate: form.visitDate,
        notes: form.notes,
      });
      setError("");
      setForm(EMPTY);
    } catch (err) {
      setError(err.message);
    }
  }

  const formContent = (
    <section className="card review-form-card">
      <div className="modal-heading">
        <h2 id="edit-review-title">{editing ? `Edit review #${editing.reviewId}` : "Add review"}</h2>
        {editing && <button type="button" className="modal-close" aria-label="Close edit dialog" onClick={onCancel}>×</button>}
      </div>
      <form onSubmit={submit}>
        <div className="grid">
          <label>User
            <select required value={form.userId} onChange={set("userId")}>
              <option value="">Select user</option>
              {users.map((u) => <option key={u.id} value={u.id}>{u.name}</option>)}
            </select>
          </label>
          <label>Venue
            <select required value={form.venueId} onChange={set("venueId")}>
              <option value="">Select venue</option>
              {venues.map((v) => (
                <option key={v.id} value={v.id}>{v.name} ({v.type}, {v.area})</option>
              ))}
            </select>
          </label>
          <label>Meal
            <select required value={form.mealPeriodId} onChange={set("mealPeriodId")}>
              <option value="">Select meal</option>
              {mealPeriods.map((m) => <option key={m.id} value={m.id}>{m.name}</option>)}
            </select>
          </label>
          <label>Occasion
            <select required value={form.occasionId} onChange={set("occasionId")}>
              <option value="">Select occasion</option>
              {occasions.map((o) => <option key={o.id} value={o.id}>{o.name}</option>)}
            </select>
          </label>
          <label>Score (0-10)
            <input required type="number" step="0.1" min="0" max="10" value={form.score} onChange={set("score")} />
          </label>
          <label>Visit date
            <input required type="date" value={form.visitDate} onChange={set("visitDate")} />
          </label>
          <label className="wide">Notes
            <input type="text" maxLength={500} value={form.notes} onChange={set("notes")} />
          </label>
        </div>
        {error && <p className="error">{error}</p>}
        <div className="actions">
          <button type="submit">{editing ? "Update" : "Add"}</button>
          {editing && <button type="button" className="secondary" onClick={onCancel}>Cancel</button>}
        </div>
      </form>
    </section>
  );

  if (!editing) return formContent;

  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => {
      if (event.target === event.currentTarget) onCancel();
    }}>
      <div role="dialog" aria-modal="true" aria-labelledby="edit-review-title">
        {formContent}
      </div>
    </div>
  );
}
