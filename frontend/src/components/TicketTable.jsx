import { Link } from 'react-router-dom'

const STATUS_COLORS = {
  OPEN: 'text-bg-primary',
  IN_PROGRESS: 'text-bg-warning',
  RESOLVED: 'text-bg-success',
  CLOSED: 'text-bg-secondary',
}

// "tickets" is a prop: the parent page passes it in
export default function TicketTable({ tickets }) {
  return (
    <div className="table-responsive">
      <table className="table table-hover">
        <thead>
          <tr>
            <th>ID</th>
            <th>Title</th>
            <th>Priority</th>
            <th>Status</th>
            <th>Creator</th>
            <th>Assignee</th>
            <th>Created</th>
          </tr>
        </thead>
        <tbody>
          {tickets.map((ticket) => (
            <tr key={ticket.id}>
              <td>{ticket.id}</td>
              <td><Link to={`/tickets/${ticket.id}`}>{ticket.title}</Link></td>
              <td>{ticket.priority}</td>
              <td><span className={`badge ${STATUS_COLORS[ticket.status]}`}>{ticket.status}</span></td>
              <td>{ticket.createdByName}</td>
              <td>{ticket.assignedToName ?? 'Unassigned'}</td>
              <td>{new Date(ticket.createdAt).toLocaleDateString()}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}