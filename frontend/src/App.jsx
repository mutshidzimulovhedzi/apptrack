import { useEffect, useState } from "react";
import { getMe, logOut } from "./api.js";
import AuthForm from "./components/AuthForm.jsx";
import Dashboard from "./components/Dashboard.jsx";

export default function App() {
  const [user, setUser] = useState(undefined); // undefined = still checking, null = logged out

  useEffect(() => {
    getMe().then(setUser);
  }, []);

  async function handleLogout() {
    await logOut();
    setUser(null);
  }

  return (
    <>
      <header>
        <h1>
          App<span>Track</span>
        </h1>
        <p>Bursary, internship &amp; graduate programme tracker</p>
        {user && (
          <div className="user">
            <span>{user.name}</span>
            <button className="ghost" onClick={handleLogout}>Log out</button>
          </div>
        )}
      </header>

      {user === undefined && <p className="loading">Loading...</p>}
      {user === null && <AuthForm onLoggedIn={() => getMe().then(setUser)} />}
      {user && <Dashboard onUnauthorized={() => setUser(null)} />}
    </>
  );
}
