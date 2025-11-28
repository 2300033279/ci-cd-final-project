import React, { useState, useContext, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { AuthContext } from '../context/AuthContext'
import '../styles/auth.css'

export default function Register() {
  const { register, user } = useContext(AuthContext)
  const navigate = useNavigate()

  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)

  useEffect(() => {
    if (user) {
      navigate('/dashboard')
    }
  }, [user, navigate])

  const submit = async (e) => {
    e.preventDefault()
    setError(null)

    try {
      await register({ name, email, password })
      // navigation handled in context
    } catch (err) {
      const msg =
        err.response?.data?.message ||
        err.response?.data?.error ||
        'Registration failed'
      setError(msg)
    }
  }

  return (
    <div className="auth-card">
      <h2>Create Account</h2>

      <form onSubmit={submit}>
        <label>Name</label>
        <input
          value={name}
          onChange={e => setName(e.target.value)}
          placeholder="Enter your name"
          required
        />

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
          value={password}
          onChange={e => setPassword(e.target.value)}
          type="password"
          placeholder="Enter a password"
          required
        />

        {error && <div className="error">{error}</div>}

        <button className="btn" type="submit">Register</button>
      </form>
    </div>
  )
}
