import { useEffect, useState } from 'react'
import api from '../api/client.js'

export default function Dashboard() {
  const [summary, setSummary] = useState(null)
  const [error, setError] = useState('')

  // Runs once, when the page opens
  useEffect(() => {
    api
      .get('/dashboard/summary')
      .then((response) => setSummary(response.data))
      .catch((err) => setError(err.response?.data?.message ?? 'Could not load the dashboard'))
  }, [])

  if (error) return <div className="alert alert-danger">{error}</div>
  if (!summary) return <p>Loading dashboard...</p>

  return (
    <div>
      <h2>Dashboard</h2>
      <p className="fs-5">Total tickets: <strong>{summary.total}</strong></p>

      <h4>By status</h4>
      <CountCards counts={summary.byStatus} />

      <h4>By priority</h4>
      <CountCards counts={summary.byPriority} />
    </div>
  )
}

// Shows one card for each entry, for example OPEN: 4
function CountCards({ counts }) {
  return (
    <div className="row g-3 mb-4">
      {Object.entries(counts).map(([name, count]) => (
        <div className="col-6 col-md-3" key={name}>
          <div className="card text-center">
            <div className="card-body">
              <div className="text-muted">{name}</div>
              <div className="fs-2">{count}</div>
            </div>
          </div>
        </div>
      ))}
    </div>
  )
}
