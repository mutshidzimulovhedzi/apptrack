import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// React runs on http://localhost:5173.
// Every request to /api is passed on to Spring Boot on port 8080,
// so the browser sees one site and the login cookie keeps working.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      "/api": "http://localhost:8080",
    },
  },
});
