import { deleteApplication, updateApplication } from "../api.js";
import { STATUSES, daysLeft, nice } from "../utils.js";

function DaysLeft({ deadline }) {
  const d = daysLeft(deadline);
  if (d < 0) return <span className="late">closed</span>;
  return <span className={d <= 7 ? "soon" : ""}>{d} days left</span>;
}

export default function ApplicationsTable({ apps, onChanged }) {
  async function changeStatus(app, status) {
    await updateApplication({ ...app, status });
    onChanged();
  }

  async function remove(app) {
    if (!window.confirm(`Delete ${app.company} – ${app.programme}?`)) return;
    await deleteApplication(app.id);
    onChanged();
  }

  return (
    <section>
      <h2>My applications <small>(soonest deadline first)</small></h2>
      {apps.length === 0 ? (
        <p className="empty">No applications yet. Add your first one above.</p>
      ) : (
        <table>
          <thead>
            <tr><th>Company</th><th>Programme</th><th>Type</th><th>Deadline</th><th>Status</th><th></th></tr>
          </thead>
          <tbody>
            {apps.map((a) => (
              <tr key={a.id}>
                <td>{a.link ? <a href={a.link} target="_blank" rel="noopener noreferrer">{a.company}</a> : a.company}</td>
                <td>{a.programme}</td>
                <td><span className="pill">{nice(a.type)}</span></td>
                <td>{a.deadline}<br /><small><DaysLeft deadline={a.deadline} /></small></td>
                <td>
                  <select value={a.status} onChange={(e) => changeStatus(a, e.target.value)}>
                    {STATUSES.map((s) => <option key={s} value={s}>{nice(s)}</option>)}
                  </select>
                </td>
                <td><button className="ghost" onClick={() => remove(a)}>Delete</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  );
}
