import { useState } from "react";
import { logIn, register } from "../api.js";

export default function AuthForm({ onLoggedIn }) {
  const [mode, setMode] = useState("login"); // "login" or "register"
  const [form, setForm] = useState({ name: "", email: "", password: "" });
  const [message, setMessage] = useState({ text: "", error: false });

  const update = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  async function handleSubmit(e) {
    e.preventDefault();
    setMessage({ text: "Please wait...", error: false });

    if (mode === "register") {
      const status = await register(form.name, form.email, form.password);
      if (status === 409) return setMessage({ text: "That email already has an account. Log in instead.", error: true });
      if (status !== 201) return setMessage({ text: "Check your details: valid email, name, and a password of at least 8 characters.", error: true });
    }

    if (await logIn(form.email, form.password)) onLoggedIn();
    else setMessage({ text: "Wrong email or password.", error: true });
  }

  return (
    <section className="auth">
      <div className="tabs">
        <button type="button" className={mode === "login" ? "on" : ""} onClick={() => setMode("login")}>Log in</button>
        <button type="button" className={mode === "register" ? "on" : ""} onClick={() => setMode("register")}>Sign up</button>
      </div>
      <form onSubmit={handleSubmit}>
        {mode === "register" && (
          <label>Name<input name="name" value={form.name} onChange={update} required maxLength={100} autoComplete="name" /></label>
        )}
        <label>Email<input name="email" type="email" value={form.email} onChange={update} required autoComplete="email" /></label>
        <label>Password<input name="password" type="password" value={form.password} onChange={update} required minLength={8} autoComplete="current-password" /></label>
        <button type="submit">{mode === "login" ? "Log in" : "Create account"}</button>
      </form>
      <p className={message.error ? "err" : ""}>{message.text}</p>
    </section>
  );
}
