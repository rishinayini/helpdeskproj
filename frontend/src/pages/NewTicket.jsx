import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/client.js'
import { useCurrentUser } from '../context/UserContext.js'

const PRIORITIES = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL']

export default function NewTicket() {
  const { users, currentUser } = useCurrentUser()

  if (!currentUser) return <p>Select a user to create a ticket.</p>

  return <TicketForm key={currentUser.id} users={users} currentUser={currentUser} />
}

function TicketForm({ users, currentUser }) {
  const [form, setForm] = useState({
    title: '',
    description: '',
    priority: 'MEDIUM',
    createdBy: currentUser.role === 'EMPLOYEE' ? currentUser.id : '',
  })
  const [fieldErrors, setFieldErrors] = useState({})
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  const navigate = useNavigate()

  function handleChange(event) {
    const { name, value } = event.target
    setForm({ ...form, [name]: value })
    setFieldErrors({ ...fieldErrors, [name]: undefined }) // clear this field's message
  }

  // Returns an object like { title: 'Title is required' }, or {} if everything is fine
  function validate() {
    const errors = {}
    if (!form.title.trim()) errors.title = 'Title is required'
    if (form.title.length > 200) errors.title = 'Title must be at most 200 characters'
    if (!form.createdBy) errors.createdBy = 'Choose an employee'
    return errors
  }

  async function handleSubmit(event) {
    event.preventDefault() // stop the browser from reloading the page
    setError('')

    const errors = validate()
    setFieldErrors(errors)
    if (Object.keys(errors).length > 0) return

    setSaving(true)
    try {
      await api.post('/tickets', { ...form, createdBy: Number(form.createdBy) })
      navigate('/tickets')
    } catch (err) {
      // The backend's error JSON has "message" and sometimes "fieldErrors"
      setError(err.response?.data?.message ?? 'Could not create the ticket')
      setFieldErrors(err.response?.data?.fieldErrors ?? {})
      setSaving(false)
    }
  }

  return (
    <div className="col-lg-8">
      <h2>New ticket</h2>
      {error && <div className="alert alert-danger">{error}</div>}

      <form onSubmit={handleSubmit} noValidate>
        <div className="mb-3">
          <label className="form-label" htmlFor="title">Title</label>
          <input
            id="title"
            name="title"
            className={`form-control ${fieldErrors.title ? 'is-invalid' : ''}`}
            value={form.title}
            onChange={handleChange}
          />
          <div className="invalid-feedback">{fieldErrors.title}</div>
        </div>

        <div className="mb-3">
          <label className="form-label" htmlFor="description">Description</label>
          <textarea
            id="description"
            name="description"
            rows="4"
            className="form-control"
            value={form.description}
            onChange={handleChange}
          />
        </div>

        <div className="mb-3">
          <label className="form-label" htmlFor="priority">Priority</label>
          <select id="priority" name="priority" className="form-select" value={form.priority} onChange={handleChange}>
            {PRIORITIES.map((priority) => <option key={priority}>{priority}</option>)}
          </select>
        </div>

        <div className="mb-3">
          <label className="form-label" htmlFor="createdBy">Reported by</label>
          <select
            id="createdBy"
            name="createdBy"
            className={`form-select ${fieldErrors.createdBy ? 'is-invalid' : ''}`}
            value={form.createdBy}
            onChange={handleChange}
          >
            <option value="">Choose an employee</option>
            {users
              .filter((user) => user.role === 'EMPLOYEE')
              .map((user) => <option key={user.id} value={user.id}>{user.name}</option>)}
          </select>
          <div className="invalid-feedback">{fieldErrors.createdBy}</div>
        </div>

        <button className="btn btn-primary" disabled={saving}>
          {saving ? 'Creating...' : 'Create ticket'}
        </button>
      </form>
    </div>
  )
}
