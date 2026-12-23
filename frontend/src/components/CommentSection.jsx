import { useState } from 'react'
import api from '../api/client.js'

export default function CommentSection({ ticket, comments, currentUser, onCommentAdded }) {
  const [text, setText] = useState('')
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    if (!text.trim()) {
      setError('Comment cannot be blank')
      return
    }

    setSaving(true)
    try {
      const response = await api.post(`/tickets/${ticket.id}/comments`, {
        userId: currentUser.id,
        comment: text,
      })
      onCommentAdded(response.data) // tell the parent page about the new comment
      setText('')
      setError('')
    } catch (err) {
      setError(err.response?.data?.message ?? 'Could not add the comment')
    } finally {
      setSaving(false) // runs whether it worked or not
    }
  }

  return (
    <section>
      <h4>Comments</h4>
      {comments.length === 0 && <p className="text-muted">No comments yet.</p>}
      {comments.map((comment) => (
        <div className="card mb-2" key={comment.id}>
          <div className="card-body py-2">
            <strong>{comment.userName}</strong>{' '}
            <small className="text-muted">{new Date(comment.createdAt).toLocaleString()}</small>
            <div>{comment.comment}</div>
          </div>
        </div>
      ))}

      {ticket.status === 'CLOSED' ? (
        <p className="text-muted">This ticket is closed, so comments are off.</p>
      ) : (
        <form onSubmit={handleSubmit}>
          <textarea
            className={`form-control ${error ? 'is-invalid' : ''}`}
            rows="3"
            aria-label="New comment"
            placeholder={`Comment as ${currentUser.name}`}
            value={text}
            onChange={(event) => setText(event.target.value)}
          />
          <div className="invalid-feedback">{error}</div>
          <button className="btn btn-primary mt-2" disabled={saving}>Add comment</button>
        </form>
      )}
    </section>
  )
}