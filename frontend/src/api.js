// All calls to the Spring Boot API live here, so components stay simple.

async function request(url, options = {}) {
  const res = await fetch(url, options);
  if (res.status === 401) throw new Error("UNAUTHORIZED");
  return res;
}

const json = (body) => ({
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify(body),
});

export async function getMe() {
  try {
    const res = await request("/api/auth/me");
    return res.ok ? res.json() : null;
  } catch {
    return null;
  }
}

export async function logIn(email, password) {
  const res = await fetch("/api/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({ email, password }),
  });
  return res.ok;
}

export async function register(name, email, password) {
  const res = await fetch("/api/auth/register", { method: "POST", ...json({ name, email, password }) });
  return res.status; // 201 created, 409 email taken, 400 invalid
}

export const logOut = () => fetch("/api/auth/logout", { method: "POST" });

export async function getApplications() {
  const res = await request("/api/applications");
  return res.json();
}

export async function addApplication(app) {
  const res = await request("/api/applications", { method: "POST", ...json(app) });
  return res.ok;
}

export async function updateApplication(app) {
  const { company, programme, type, link, deadline, notes, status } = app;
  await request(`/api/applications/${app.id}`, {
    method: "PUT",
    ...json({ company, programme, type, link, deadline, notes, status }),
  });
}

export const deleteApplication = (id) => request(`/api/applications/${id}`, { method: "DELETE" });

export async function sendReminderNow() {
  const res = await request("/api/reminders/send-now", { method: "POST" });
  const data = await res.json().catch(() => ({}));
  return { ok: res.ok, ...data };
}
