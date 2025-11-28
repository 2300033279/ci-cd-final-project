import React, { useState } from 'react'
import { groupsAPI } from '../services/api'

export default function AddExpense({ groupId, members, onAdded }) {
  const [title, setTitle] = useState('')
  const [amount, setAmount] = useState('')
  const [paidBy, setPaidBy] = useState('')
  const [splitType, setSplitType] = useState('equal')  // equal | custom
  const [shares, setShares] = useState({})
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const submit = async (e) => {
    e.preventDefault()
    setError(null)
    setLoading(true)

    try {
      const payload = {
        title,
        amount: parseFloat(amount),
        paid_by: paidBy,
        split_type: splitType,
        shares
      }

      const res = await groupsAPI.addExpense(groupId, payload)

      // Pass created expense back to parent
      onAdded(res.data)

      // Reset fields
      setTitle('')
      setAmount('')
      setPaidBy('')
      setShares({})
    } catch (err) {
      console.error(err)
      setError('Failed to add expense')
    } finally {
      setLoading(false)
    }
  }

  const updateShare = (memberId, value) => {
    setShares(prev => ({
      ...prev,
      [memberId]: Number(value)
    }))
  }

  return (
    <form className="mini-form expense-form" onSubmit={submit}>

      <input
        placeholder="Expense title"
        value={title}
        onChange={e => setTitle(e.target.value)}
        required
      />

      <input
        placeholder="Amount"
        type="number"
        step="0.01"
        value={amount}
        onChange={e => setAmount(e.target.value)}
        required
      />

      <label>Paid By</label>
      <select
        value={paidBy}
        onChange={e => setPaidBy(e.target.value)}
        required
      >
        <option value="">Select member</option>
        {members.map(m => (
          <option key={m.id} value={m.id}>
            {m.name}
          </option>
        ))}
      </select>

      <label>Split Type</label>
      <select
        value={splitType}
        onChange={e => setSplitType(e.target.value)}
      >
        <option value="equal">Equal</option>
        <option value="custom">Custom</option>
      </select>

      {splitType === 'custom' && (
        <div className="custom-split">
          {members.map(m => (
            <div key={m.id} className="member-split">
              <label>{m.name}</label>
              <input
                type="number"
                step="0.01"
                value={shares[m.id] || ''}
                onChange={e => updateShare(m.id, e.target.value)}
              />
            </div>
          ))}
        </div>
      )}

      {error && <div className="error">{error}</div>}

      <button className="btn" disabled={loading}>
        {loading ? 'Adding...' : 'Add Expense'}
      </button>

    </form>
  )
}
