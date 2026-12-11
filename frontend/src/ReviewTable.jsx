export default function ReviewTable({ rows, stats, onEdit, onDelete }) {
  return (
    <section className="card">
      <h2>Report</h2>
      {stats && (
        <p className="stats">
          <b>{stats.count}</b> reviews
          {stats.count > 0 && (
            <> | avg score <b>{stats.avgScore}</b> | min <b>{stats.minScore}</b> | max <b>{stats.maxScore}</b></>
          )}
        </p>
      )}
      <div className="scroll">
        <table>
          <thead>
            <tr>
              <th>User</th><th>Venue</th><th>Type</th><th>Cuisine</th><th>Area</th>
              <th>Price</th><th>Dining $</th><th>Meal</th><th>Occasion</th><th>Score</th><th>Visited</th>
              <th>Notes</th><th></th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r.reviewId}>
                <td>{r.username}</td>
                <td>{r.venueName}</td>
                <td>{r.venueType}</td>
                <td>{r.cuisine}</td>
                <td>{r.area}</td>
                <td>{"$".repeat(r.priceLevel)}</td>
                <td>{r.acceptsDiningDollars ? "Yes" : "No"}</td>
                <td>{r.mealPeriod}</td>
                <td>{r.occasion}</td>
                <td>{r.score.toFixed(1)}</td>
                <td>{r.visitDate}</td>
                <td>{r.notes}</td>
                <td className="row-actions">
                  <button onClick={() => onEdit(r)}>Edit</button>
                  <button className="danger" onClick={() => onDelete(r)}>Delete</button>
                </td>
              </tr>
            ))}
            {rows.length === 0 && (
              <tr><td colSpan={13}>No reviews match.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}
