import React, { useState, useContext, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'
import Navbar from '../components/Navbar'
import '../styles/auth.css'

export default function Login() {
  const { login, user } = useContext(AuthContext)
  const navigate = useNavigate()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)

  useEffect(() => {
    if (user) navigate('/dashboard')
  }, [user, navigate])

  const submit = async (e) => {
    e.preventDefault()
    setError(null)

    try {
      await login({ email, password })
    } catch (err) {
      const msg =
        err.response?.data?.message ||
        err.response?.data?.error ||
        'Login failed'
      setError(msg)
    }
  }

  return (
    <>
      <Navbar />

      <div className="auth-card">
        <h2>Login</h2>

        <form onSubmit={submit}>
          <label>Email</label>
          <input
            value={email}
            onChange={e => setEmail(e.target.value)}
            type="email"
            placeholder="Enter your email"
            required
          />

          <label>Password</label>
          <input
            type="password"
            value={password}
            onChange={e => setPassword(e.target.value)}
            placeholder="Enter your password"
            required
          />

          {error && <div className="error">{error}</div>}

          <button className="btn" type="submit">
            Login
          </button>
        </form>
      </div>
    </>
  )
}
