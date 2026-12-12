import { useState } from "react";
import { addApplication } from "../api.js";
import { TYPES } from "../utils.js";

const EMPTY = { company: "", programme: "", type: "BURSARY", deadline: "", link: "" };

export default function AddForm({ onAdded }) {
  const [form, setForm] = useState(EMPTY);
  const [message, setMessage] = useState({ text: "", error: false });

  const update = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  async function handleSubmit(e) {
    e.preventDefault();
    const data = { ...form, status: "NOT_APPLIED" };
    if (!data.link) delete data.link;

    if (await addApplication(data)) {
      setMessage({ text: "Added.", error: false });
      setForm(EMPTY);
      onAdded();
    } else {
      setMessage({ text: "Could not add it. Check the required fields.", error: true });
    }
  }

  return (
    <section>
      <h2>Add an application</h2>
      <form className="grid" onSubmit={handleSubmit}>
        <label>Company *<input name="company" value={form.company} onChange={update} required maxLength={150} placeholder="e.g. Standard Bank" /></label>
        <label>Programme *<input name="programme" value={form.programme} onChange={update} required maxLength={200} placeholder="e.g. IT Graduate Programme 2027" /></label>
        <label>Type *
          <select name="type" value={form.type} onChange={update}>
            {TYPES.map(([value, label]) => <option key={value} value={value}>{label}</option>)}
          </select>
        </label>
        <label>Deadline *<input name="deadline" type="date" value={form.deadline} onChange={update} required /></label>
        <label>Link<input name="link" type="url" value={form.link} onChange={update} placeholder="https://..." /></label>
        <button type="submit">Add</button>
      </form>
      <p className={message.error ? "err" : "ok"}>{message.text}</p>
    </section>
  );
}
