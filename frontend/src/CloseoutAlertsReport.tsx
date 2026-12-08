import { useEffect, useState } from "react";

interface Tile {
  key: string;
  label: string;
  value: number;
  trend: number;
}

interface Row {
  fain: string;
  alerts: string[];
  recipient: string;
  budgetPeriod: string;
  projectPeriod: string;
  daysUntilProjectPeriodEnd: number | null;
  status: string;
  gms: string;
  gmo: string;
  po: string;
  pao: string;
}

interface Report {
  tiles: Tile[];
  alertFilter: string[];
  rows: Row[];
}

function trendText(t: number): string {
  if (t > 0) return `▲ up ${t}`;
  if (t < 0) return `▼ down ${Math.abs(t)}`;
  return "– no change";
}

export default function CloseoutAlertsReport() {
  const [report, setReport] = useState<Report | null>(null);
  const [error, setError] = useState(false);

  useEffect(() => {
    fetch("/api/reports/closeout-alerts")
      .then((r) => {
        if (!r.ok) throw new Error("failed");
        return r.json() as Promise<Report>;
      })
      .then(setReport)
      .catch(() => setError(true));
  }, []);

  return (
    <section aria-labelledby="closeout-title">
      <h1 id="closeout-title">Closeout Alerts</h1>
      <div role="status">
        {error ? "The report could not be loaded." : report ? "" : "Loading…"}
      </div>
      {report && (
        <>
          <ul aria-label="Summary tiles" style={{ display: "flex", gap: 16, listStyle: "none", padding: 0 }}>
            {report.tiles.map((t) => (
              <li key={t.key} style={{ border: "1px solid #888", padding: 12 }}>
                <div>{t.label}</div>
                <strong style={{ fontSize: 24 }}>{t.value}</strong>
                <div>{trendText(t.trend)}</div>
              </li>
            ))}
          </ul>
          <p>
            <label htmlFor="alert-filter">Alert filter</label>{" "}
            <input
              id="alert-filter"
              type="text"
              readOnly
              value={report.alertFilter.join(", ")}
            />
          </p>
          <table>
            <caption>Closeout alerts</caption>
            <thead>
              <tr>
                <th scope="col">FAIN</th>
                <th scope="col">Alerts</th>
                <th scope="col">Recipient</th>
                <th scope="col">Budget Period</th>
                <th scope="col">Project Period</th>
                <th scope="col">Days Until Project Period End Date</th>
                <th scope="col">Status</th>
                <th scope="col">GMS</th>
                <th scope="col">GMO</th>
                <th scope="col">PO</th>
                <th scope="col">PAO</th>
              </tr>
            </thead>
            <tbody>
              {report.rows.length === 0 ? (
                <tr>
                  <td colSpan={11}>No closeout alerts.</td>
                </tr>
              ) : (
                report.rows.map((r) => (
                  <tr key={r.fain}>
                    <td>{r.fain}</td>
                    <td>{r.alerts.join(", ")}</td>
                    <td>{r.recipient}</td>
                    <td>{r.budgetPeriod}</td>
                    <td>{r.projectPeriod}</td>
                    <td>{r.daysUntilProjectPeriodEnd ?? ""}</td>
                    <td>{r.status}</td>
                    <td>{r.gms}</td>
                    <td>{r.gmo}</td>
                    <td>{r.po}</td>
                    <td>{r.pao}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </>
      )}
    </section>
  );
}
