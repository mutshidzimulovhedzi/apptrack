import { useState } from "react";
import { sendReminderNow } from "../api.js";

export default function Reminders() {
  const [message, setMessage] = useState({ text: "", error: false });

  async function handleClick() {
    setMessage({ text: "Sending...", error: false });
    const r = await sendReminderNow().catch(() => ({ ok: false }));
    if (r.ok && r.applications > 0) setMessage({ text: `Sent to ${r.sentTo}: ${r.applications} deadline(s) in the next 7 days.`, error: false });
    else if (r.ok) setMessage({ text: "Nothing due in the next 7 days, so no email was sent.", error: false });
    else setMessage({ text: r.error || "Something went wrong.", error: true });
  }

  return (
    <section className="reminders">
      <div>
        <h2>Deadline reminders</h2>
        <small>Every morning at 08:00 you get an email when a "Not applied" deadline is 7 days or 1 day away.</small>
      </div>
      <button type="button" onClick={handleClick}>Email me my upcoming deadlines</button>
      <p className={message.error ? "err" : "ok"}>{message.text}</p>
    </section>
  );
}
