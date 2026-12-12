import { useCallback, useEffect, useState } from "react";
import { getApplications } from "../api.js";
import Stats from "./Stats.jsx";
import AddForm from "./AddForm.jsx";
import Reminders from "./Reminders.jsx";
import ApplicationsTable from "./ApplicationsTable.jsx";

export default function Dashboard({ onUnauthorized }) {
  const [apps, setApps] = useState([]);

  // Reload the list from the API. If the session expired, go back to login.
  const reload = useCallback(async () => {
    try {
      setApps(await getApplications());
    } catch {
      onUnauthorized();
    }
  }, [onUnauthorized]);

  useEffect(() => {
    reload();
  }, [reload]);

  return (
    <main>
      <Stats apps={apps} />
      <AddForm onAdded={reload} />
      <Reminders />
      <ApplicationsTable apps={apps} onChanged={reload} />
    </main>
  );
}
