import React, { useEffect, useState } from 'react'
import { groupsAPI } from '../services/api'
import { calculateBalances } from '../utils/calc'

export default function ExpenseList({ groupId, initialExpenses = [] }) {
  const [expenses, setExpenses] = useState(initialExpenses)
  const [loading, setLoading] = useState(!initialExpenses.length)
  const [error, setError] = useState(null)

  useEffect(() => {
    if (!initialExpenses.length) {
      loadExpenses()
    }
  }, []) // eslint-disable-line react-hooks/exhaustive-deps

  const loadExpenses = async () => {
    setLoading(true)
    setError(null)

    try {
      const res = await groupsAPI.listExpenses(groupId)
      setExpenses(res.data)
    } catch (err) {
      console.error(err)
      setError("Failed to load expenses")
    } finally {
      setLoading(false)
    }
  }

  const balances = calculateBalances(expenses)

  return (
    <div>
      {loading ? (
        <div>Loading expenses...</div>
      ) : error ? (
        <div className="error">{error}</div>
      ) : (
        <>
          {/* Balances Box */}
          <div className="balances">
            <h4>Balances</h4>
            {Object.entries(balances).length === 0 ? (
              <div>No expenses yet.</div>
            ) : (
              Object.entries(balances).map(([member, amt]) => (
                <div key={member}>
                  {member}: {amt >= 0 ? `is owed ${amt.toFixed(2)}` : `owes ${Math.abs(amt).toFixed(2)}`}
                </div>
              ))
            )}
          </div>

          {/* Expense List */}
          <ul className="expense-list">
            {expenses.map((exp) => (
              <li key={exp.id} className="expense-item">
                <div className="title">{exp.title}</div>
                <div className="meta">
                  Amount: {exp.amount} | Paid by {exp.paid_by_name}
                </div>
              </li>
            ))}
          </ul>
        </>
      )}
    </div>
  )
}
