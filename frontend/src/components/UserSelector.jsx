import { useCurrentUser } from '../context/UserContext.js'

export default function UserSelector() {
  const { users, currentUser, setCurrentUserId, error } = useCurrentUser()

  if (error) return <span className="text-warning">{error}</span>
  if (!currentUser) return <span className="text-light">No user selected</span>

  return (
    <select
      className="form-select form-select-sm w-auto"
      aria-label="Current user"
      value={currentUser.id}
      onChange={(event) => setCurrentUserId(Number(event.target.value))}
    >
      {users.map((user) => (
        <option key={user.id} value={user.id}>
          {user.name} ({user.role})
        </option>
      ))}
    </select>
  )
}