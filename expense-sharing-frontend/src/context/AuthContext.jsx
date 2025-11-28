import React, { createContext, useState, useEffect } from 'react'
import { authAPI } from '../services/api'
import { useNavigate } from 'react-router-dom'

export const AuthContext = createContext()

const AuthProviderComponent = ({ children }) => {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const navigate = useNavigate()

  useEffect(() => {
    const checkAuth = async () => {
      const token = localStorage.getItem('token')
      if (!token) {
        setLoading(false)
        return
      }

      try {
        const res = await authAPI.me()
        setUser(res.data)
      } catch (err) {
        localStorage.removeItem('token')
        setUser(null)
      } finally {
        setLoading(false)
      }
    }

    checkAuth()
  }, [])

  const login = async (credentials) => {
    try {
      const res = await authAPI.login(credentials)
      const { token, user } = res.data
      localStorage.setItem('token', token)
      setUser(user)
      navigate('/dashboard')
    } catch (err) {
      throw err
    }
  }

  const register = async (payload) => {
    try {
      const res = await authAPI.register(payload)
      const { token, user } = res.data
      localStorage.setItem('token', token)
      setUser(user)
      navigate('/dashboard')
    } catch (err) {
      throw err
    }
  }

  const logout = () => {
    localStorage.removeItem('token')
    setUser(null)
    navigate('/login')
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, logout, register }}>
      {children}
    </AuthContext.Provider>
  )
}

export default AuthProviderComponent
