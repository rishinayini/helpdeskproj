import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../api/client.js'
import TicketTable from '../components/TicketTable.jsx'
import { useCurrentUser } from '../context/UserContext.js'

const STATUSES = ['OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED']
const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL']
const NO_FILTERS = { search: '', status: '', priority: '', assignedTo: '' }

export default function TicketList() {
  const { users, currentUser } = useCurrentUser()

  if (!currentUser) return <p>Select a user to see tickets.</p>

  // A new key makes React start fresh, so filters and page reset when you switch user
  return <TicketBrowser key={currentUser.id} users={users} currentUser={currentUser} />
}

function TicketBrowser({ users, currentUser }) {
  const [filters, setFilters] = useState(NO_FILTERS)
  const [page, setPage] = useState(0)
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')

  const { id: userId, role } = currentUser

  // Runs again whenever a value in the [ ] list at the end changes
  useEffect(() => {
    let outdated = false

    const params = {
      page,
      size: 10,
      search: filters.search || undefined, // undefined = leave it out of the URL
      status: filters.status || undefined,
      priority: filters.priority || undefined,
      assignedTo: filters.assignedTo || undefined,
    }
    if (role === 'EMPLOYEE') params.createdBy = userId // only tickets they created
    if (role === 'SUPPORT_AGENT') params.assignedTo = userId // only tickets assigned to them

    api
      .get('/tickets', { params })
      .then((response) => {
        if (outdated) return
        setResult(response.data)
        setError('')
      })
      .catch(() => {
        if (!outdated) setError('Could not load tickets')
      })

    // If the filters change before the reply arrives, ignore the old reply
    return () => {
      outdated = true
    }
  }, [filters, page, userId, role])

  function handleFilterChange(event) {
    const { name, value } = event.target
    setFilters({ ...filters, [name]: value })
    setPage(0) // new filter, so go back to the first page
  }

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h2>Tickets</h2>
        <Link to="/tickets/new" className="btn btn-primary">New ticket</Link>
      </div>

      <div className="row g-2 mb-3">
        <div className="col-md">
          <input
            className="form-control"
            name="search"
            placeholder="Search by title"
            aria-label="Search by title"
            value={filters.search}
            onChange={handleFilterChange}
          />
        </div>
        <div className="col-md">
          <select className="form-select" name="status" aria-label="Status" value={filters.status} onChange={handleFilterChange}>
            <option value="">All statuses</option>
            {STATUSES.map((status) => <option key={status}>{status}</option>)}
          </select>
        </div>
        <div className="col-md">
          <select className="form-select" name="priority" aria-label="Priority" value={filters.priority} onChange={handleFilterChange}>
            <option value="">All priorities</option>
            {PRIORITIES.map((priority) => <option key={priority}>{priority}</option>)}
          </select>
        </div>
        {role === 'ADMIN' && (
          <div className="col-md">
            <select className="form-select" name="assignedTo" aria-label="Assignee" value={filters.assignedTo} onChange={handleFilterChange}>
              <option value="">All assignees</option>
              {users
                .filter((user) => user.role === 'SUPPORT_AGENT')
                .map((user) => <option key={user.id} value={user.id}>{user.name}</option>)}
            </select>
          </div>
        )}
      </div>

      {error && <div className="alert alert-danger">{error}</div>}
      {!error && !result && <p>Loading tickets...</p>}
      {!error && result && result.content.length === 0 && <p>No tickets found.</p>}
      {!error && result && result.content.length > 0 && (
        <>
          <TicketTable tickets={result.content} />
          <div className="d-flex justify-content-between align-items-center">
            <button className="btn btn-outline-secondary" disabled={page === 0} onClick={() => setPage(page - 1)}>
              Previous
            </button>
            <span>Page {result.page + 1} of {result.totalPages} ({result.totalElements} tickets)</span>
            <button className="btn btn-outline-secondary" disabled={page + 1 >= result.totalPages} onClick={() => setPage(page + 1)}>
              Next
            </button>
          </div>
        </>
      )}
    </div>
  )
}