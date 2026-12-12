import { daysLeft } from "../utils.js";

export default function Stats({ apps }) {
  const count = (status) => apps.filter((a) => a.status === status).length;
  const dueSoon = apps.filter((a) => {
    const d = daysLeft(a.deadline);
    return d >= 0 && d <= 7;
  }).length;

  const stats = [
    ["Total", apps.length],
    ["Applied", count("APPLIED")],
    ["Interviews", count("INTERVIEW")],
    ["Offers", count("OFFER")],
    ["Due in 7 days", dueSoon],
  ];

  return (
    <div className="stats">
      {stats.map(([label, n]) => (
        <div className="stat" key={label}>
          <b>{n}</b>
          <small>{label}</small>
        </div>
      ))}
    </div>
  );
}
