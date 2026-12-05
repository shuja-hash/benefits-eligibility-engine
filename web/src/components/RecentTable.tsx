import type { Determination } from '../types'
import { OutcomeBadge } from './OutcomeBadge'

export function RecentTable({ rows }: { rows: Determination[] }) {
  return (
    <section className="panel">
      <h2>Recent determinations</h2>
      {rows.length === 0 ? (
        <p className="empty">No determinations yet. Run one to see it here.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Case</th>
                <th>Outcome</th>
                <th>Reason</th>
                <th>When</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((row) => (
                <tr key={row.id}>
                  <td className="case"><code>{row.caseNumber}</code></td>
                  <td><OutcomeBadge outcome={row.outcome} /></td>
                  <td>{row.reason}</td>
                  <td className="when">{new Date(row.createdAt).toLocaleTimeString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
