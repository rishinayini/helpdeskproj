import { useState } from 'react'
import api from '../api/client.js'
import { useCurrentUser } from '../context/UserContext.js'

const ROLES = ['EMPLOYEE', 'SUPPORT_AGENT', 'ADMIN']
const EMPTY_FORM = { name: '', email: '', role: 'EMPLOYEE' }

export default function Users() {
  const { users, addUser, error: loadError } = useCurrentUser()
  const [form, setForm] = useState(EMPTY_FORM)
  const [fieldErrors, setFieldErrors] = useState({})
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  function handleChange(event) {
    const { name, value } = event.target
    setForm({ ...form, [name]: value })
    setFieldErrors({ ...fieldErrors, [name]: undefined }) // clear this field's message
  }

  async function handleSubmit(event) {
    event.preventDefault() // stop the browser from reloading the page
    setSaving(true)
    setError('')
    setFieldErrors({})
    try {
      const response = await api.post('/users', form)
      addUser(response.data) // update the shared list
      setForm(EMPTY_FORM)
    } catch (err) {
      // The backend checks the fields and sends back the messages
      setError(err.response?.data?.message ?? 'Could not create the user')
      setFieldErrors(err.response?.data?.fieldErrors ?? {})
    } finally {
      setSaving(false)
    }
  }

  return (
    <div>
      <h2>Users</h2>
      {loadError && <div className="alert alert-danger">{loadError}</div>}

      <div className="table-responsive">
        <table className="table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Email</th>
              <th>Role</th>
            </tr>
          </thead>
          <tbody>
            {users.map((user) => (
              <tr key={user.id}>
                <td>{user.id}</td>
                <td>{user.name}</td>
                <td>{user.email}</td>
                <td>{user.role}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <h4>Add a user</h4>
      {error && <div className="alert alert-danger">{error}</div>}

      <form className="col-lg-6" onSubmit={handleSubmit} noValidate>
        <div className="mb-3">
          <label className="form-label" htmlFor="name">Name</label>
          <input
            id="name"
            name="name"
            className={`form-control ${fieldErrors.name ? 'is-invalid' : ''}`}
            value={form.name}
            onChange={handleChange}
          />
          <div className="invalid-feedback">{fieldErrors.name}</div>
        </div>

        <div className="mb-3">
          <label className="form-label" htmlFor="email">Email</label>
          <input
            id="email"
            name="email"
            type="email"
            className={`form-control ${fieldErrors.email ? 'is-invalid' : ''}`}
            value={form.email}
            onChange={handleChange}
          />
          <div className="invalid-feedback">{fieldErrors.email}</div>
        </div>

        <div className="mb-3">
          <label className="form-label" htmlFor="role">Role</label>
          <select
            id="role"
            name="role"
            className="form-select"
            value={form.role}
            onChange={handleChange}
          >
            {ROLES.map((role) => <option key={role} value={role}>{role}</option>)}
          </select>
        </div>

        <button className="btn btn-primary" disabled={saving}>Add user</button>
      </form>
    </div>
  )
}