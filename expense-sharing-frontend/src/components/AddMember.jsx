import React, { useState } from 'react'
import { groupsAPI } from '../services/api'

export default function AddMember({ groupId, onAdded }) {
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    setLoading(true)

    try {
      const payload = { name, email }
      const res = await groupsAPI.addMember(groupId, payload)

      // send added member to parent
      onAdded(res.data)

      // reset fields
      setName('')
      setEmail('')
    } catch (err) {
      console.error(err)
      setError('Failed to add member')
    } finally {
      setLoading(false)
    }
  }

  return (
    <form className="mini-form" onSubmit={submit}>
      <input
        placeholder="Member name"
        value={name}
        onChange={e => setName(e.target.value)}
        required
      />

      <input
        placeholder="Member email (optional)"
        value={email}
        onChange={e => setEmail(e.target.value)}
      />

      <button className="btn" disabled={loading}>
        {loading ? 'Adding...' : 'Add Member'}
      </button>

      {error && <div className="error">{error}</div>}
    </form>
  )
}
