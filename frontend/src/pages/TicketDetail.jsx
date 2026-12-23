import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import api from '../api/client.js'
import CommentSection from '../components/CommentSection.jsx'
import { useCurrentUser } from '../context/UserContext.js'

// Which status comes after each one (CLOSED is the end)
const NEXT_STATUS = {
  OPEN: 'IN_PROGRESS',
  IN_PROGRESS: 'RESOLVED',
  RESOLVED: 'CLOSED',
}

export default function TicketDetail() {
  const { id } = useParams() // the number in /tickets/5
  const { users, currentUser } = useCurrentUser()
  const [ticket, setTicket] = useState(null)
  const [comments, setComments] = useState([])
  const [agentId, setAgentId] = useState('')
  const [loadError, setLoadError] = useState('')
  const [updateError, setUpdateError] = useState('')
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    let outdated = false

    // Load the ticket and its comments at the same time
    Promise.all([api.get(`/tickets/${id}`), api.get(`/tickets/${id}/comments`)])
      .then(([ticketResponse, commentsResponse]) => {
        if (outdated) return
        setTicket(ticketResponse.data)
        setComments(commentsResponse.data)
        setLoadError('')
      })
      .catch((err) => {
        if (!outdated) setLoadError(err.response?.data?.message ?? 'Could not load the ticket')
      })

    return () => {
      outdated = true
    }
  }, [id])

  // Used by both assign and status: send the change, then show the updated ticket
  async function updateTicket(action, body) {
    setSaving(true)
    setUpdateError('')
    try {
      const response = await api.patch(`/tickets/${id}/${action}`, body)
      setTicket(response.data)
    } catch (err) {
      setUpdateError(err.response?.data?.message ?? 'Could not update the ticket')
    } finally {
      setSaving(false)
    }
  }

  if (loadError) return <div className="alert alert-danger">{loadError}</div>
  if (!ticket || !currentUser) return <p>Loading ticket...</p>

  const nextStatus = NEXT_STATUS[ticket.status]
  const canAssign = currentUser.role === 'ADMIN' && ticket.status !== 'CLOSED'
  const canChangeStatus = nextStatus && ticket.assignedToId === currentUser.id

  return (
    <div className="col-lg-8">
      <Link to="/tickets">Back to tickets</Link>
      <h2 className="mt-2">#{ticket.id} {ticket.title}</h2>
      <p>{ticket.description || 'No description'}</p>

      <ul className="list-group mb-3">
        <li className="list-group-item"><strong>Status:</strong> {ticket.status}</li>
        <li className="list-group-item"><strong>Priority:</strong> {ticket.priority}</li>
        <li className="list-group-item"><strong>Created by:</strong> {ticket.createdByName}</li>
        <li className="list-group-item"><strong>Assigned to:</strong> {ticket.assignedToName ?? 'Unassigned'}</li>
        <li className="list-group-item"><strong>Created:</strong> {new Date(ticket.createdAt).toLocaleString()}</li>
        <li className="list-group-item"><strong>Updated:</strong> {new Date(ticket.updatedAt).toLocaleString()}</li>
      </ul>

      {updateError && <div className="alert alert-danger">{updateError}</div>}

      {canAssign && (
        <div className="d-flex gap-2 mb-3">
          <select
            className="form-select w-auto"
            aria-label="Support agent"
            value={agentId}
            onChange={(event) => setAgentId(event.target.value)}
          >
            <option value="">Choose an agent</option>
            {users
              .filter((user) => user.role === 'SUPPORT_AGENT')
              .map((user) => <option key={user.id} value={user.id}>{user.name}</option>)}
          </select>
          <button
            className="btn btn-primary"
            disabled={saving || !agentId}
            onClick={() => updateTicket('assign', { assignedTo: Number(agentId) })}
          >
            Assign
          </button>
        </div>
      )}

      {canChangeStatus && (
        <button
          className="btn btn-success mb-3"
          disabled={saving}
          onClick={() => updateTicket('status', { status: nextStatus })}
        >
          Move to {nextStatus}
        </button>
      )}

      <CommentSection
        ticket={ticket}
        comments={comments}
        currentUser={currentUser}
        onCommentAdded={(comment) => setComments([...comments, comment])}
      />
    </div>
  )
}