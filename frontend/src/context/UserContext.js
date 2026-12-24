import { createContext, useContext } from 'react'

export const UserContext = createContext(null)

// Any component can call this to find out who is selected
export function useCurrentUser() {
  return useContext(UserContext)
}