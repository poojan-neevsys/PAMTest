import { useEffect, useState } from 'react';

interface TrendPoint { period: string; count: number }
interface Tile {
  title: string;
  grantsWithAvailableCarryover: number;
  trend: TrendPoint[];
  remainingAmountTotal: number;
  remainingPercentOfAuthorized: number;
}
interface Row {
  fain: string;
  alerts: string[];
  recipient: string;
  projectPeriodStart: string;
  projectPeriodEnd: string;
  daysUntilProjectPeriodEnd: number;
  remainingAmount: number;
  status: string;
  gms: string;
  gmo: string;
  po: string;
  pao: string;
}
interface Report { tile: Tile; alertFilter: string; rows: Row[] }

const money = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' });
const ALERT_OPTIONS = ['Carryover Available'];

export default function CarryoverAlertsReport() {
  const [report, setReport] = useState<Report | null>(null);
  const [error, setError] = useState(false);
  const [alertFilter, setAlertFilter] = useState('Carryover Available');

  useEffect(() => {
    fetch('/api/reports/carryover-alerts', { credentials: 'same-origin' })
      .then((r) => {
        if (!r.ok) throw new Error('failed');
        return r.json() as Promise<Report>;
      })
      .then((data) => setReport(data))
      .catch(() => setError(true));
  }, []);

  if (error) return <p role="alert">The Carryover Alerts report could not be loaded.</p>;
  if (!report) return <p role="status">Loading Carryover Alerts…</p>;

  const { tile } = report;
  const rows = report.rows.filter((r) => r.alerts.includes(alertFilter));

  return (
    <main>
      <h1>Carryover Alerts</h1>

      <section aria-labelledby="tile-title">
        <h2 id="tile-title">{tile.title}</h2>
        <p>
          <strong>{tile.grantsWithAvailableCarryover}</strong> grants
        </p>
        <table>
          <caption>Trend</caption>
          <thead>
            <tr><th scope="col">Period</th><th scope="col">Grants</th></tr>
          </thead>
          <tbody>
            {tile.trend.length === 0 ? (
              <tr><td colSpan={2}>No trend data</td></tr>
            ) : (
              tile.trend.map((t) => (
                <tr key={t.period}><td>{t.period}</td><td>{t.count}</td></tr>
              ))
            )}
          </tbody>
        </table>
        <p>
          Remaining Amount: <strong>{money.format(tile.remainingAmountTotal)}</strong> (
          {tile.remainingPercentOfAuthorized.toFixed(2)}% of authorized)
        </p>
      </section>

      <section aria-labelledby="grid-title">
        <h2 id="grid-title">Grants</h2>
        <label htmlFor="alert-filter">Alert </label>
        <select id="alert-filter" value={alertFilter} onChange={(e) => setAlertFilter(e.target.value)}>
          {ALERT_OPTIONS.map((o) => <option key={o} value={o}>{o}</option>)}
        </select>
        <table>
          <thead>
            <tr>
              <th scope="col">FAIN</th>
              <th scope="col">Alerts</th>
              <th scope="col">Recipient</th>
              <th scope="col">Project Period</th>
              <th scope="col">Days Until Project Period End Date</th>
              <th scope="col">Remaining Amount</th>
              <th scope="col">Status</th>
              <th scope="col">GMS</th>
              <th scope="col">GMO</th>
              <th scope="col">PO</th>
              <th scope="col">PAO</th>
            </tr>
          </thead>
          <tbody>
            {rows.length === 0 ? (
              <tr><td colSpan={11}>No grants found</td></tr>
            ) : (
              rows.map((r) => (
                <tr key={r.fain}>
                  <td>{r.fain}</td>
                  <td>{r.alerts.join(', ')}</td>
                  <td>{r.recipient}</td>
                  <td>{r.projectPeriodStart} – {r.projectPeriodEnd}</td>
                  <td>{r.daysUntilProjectPeriodEnd}</td>
                  <td>{money.format(r.remainingAmount)}</td>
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
      </section>
    </main>
  );
}
