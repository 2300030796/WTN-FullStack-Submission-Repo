import React, { createContext, useContext, useState } from 'react'

// Topic 17 & 18: Context API + Authentication Context
const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)

  const login = (username, role = 'STUDENT') => {
    setUser({ username, role, loggedInAt: new Date().toLocaleTimeString() })
  }

  const logout = () => setUser(null)

  return (
    <AuthContext.Provider value={{ user, login, logout, isAuthenticated: Boolean(user) }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
