import { useEffect, useState } from 'react'
import api from '../api/client.js'
import { UserContext } from './UserContext.js'

export default function UserProvider({ children }) {
  const [users, setUsers] = useState([])
  const [currentUserId, setCurrentUserId] = useState(null)
  const [error, setError] = useState('')

  // Runs once, when the app first loads
  useEffect(() => {
    api
      .get('/users')
      .then((response) => {
        setUsers(response.data)
        setCurrentUserId(response.data[0]?.id ?? null)
      })
      .catch(() => setError('Could not load users'))
  }, [])

  const currentUser = users.find((user) => user.id === currentUserId) ?? null

  return (
    <UserContext value={{ users, currentUser, setCurrentUserId, error }}>
      {children}
    </UserContext>
  )
}