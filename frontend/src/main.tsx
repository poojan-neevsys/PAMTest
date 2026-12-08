import React from "react";
import { createRoot } from "react-dom/client";
import CloseoutAlertsReport from "./CloseoutAlertsReport";

createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <main>
      <CloseoutAlertsReport />
    </main>
  </React.StrictMode>
);
