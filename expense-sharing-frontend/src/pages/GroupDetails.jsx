import React, { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { groupsAPI } from '../services/api'

import AddMember from '../components/AddMember'
import AddExpense from '../components/AddExpense'
import ExpenseList from '../components/ExpenseList'

import '../styles/group.css'

export default function GroupDetails() {
  const { id } = useParams()
  const [group, setGroup] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    load()
  }, [id]) // eslint-disable-line react-hooks/exhaustive-deps

  const load = async () => {
    setLoading(true)
    setError(null)

    try {
      const res = await groupsAPI.details(id)
      setGroup(res.data)
    } catch (err) {
      console.error(err)
      setError("Failed to load group")
    } finally {
      setLoading(false)
    }
  }

  const onMemberAdded = (member) => {
    setGroup(prev => ({
      ...prev,
      members: [...(prev.members || []), member]
    }))
  }

  const onExpenseAdded = (expense) => {
    setGroup(prev => ({
      ...prev,
      expenses: [...(prev.expenses || []), expense]
    }))
  }

  if (loading) return <div>Loading group...</div>
  if (error) return <div className="error">{error}</div>
  if (!group) return <div>Group not found</div>

  return (
    <div>
      <div className="group-top">
        <h2>{group.name}</h2>
        <div className="group-meta">
          {group.members?.length || 0} members
        </div>
      </div>

      <div className="group-actions-row">
        <AddMember
          groupId={id}
          onAdded={onMemberAdded}
        />

        <AddExpense
          groupId={id}
          members={group.members || []}
          onAdded={onExpenseAdded}
        />
      </div>

      <h3>Expenses</h3>

      <ExpenseList
        groupId={id}
        initialExpenses={group.expenses || []}
      />
    </div>
  )
}
