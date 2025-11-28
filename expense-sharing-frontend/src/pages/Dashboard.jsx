import React, { useEffect, useState } from 'react'
import { groupsAPI } from '../services/api'
import GroupCard from '../components/GroupCard'
import '../styles/dashboard.css'

export default function Dashboard() {
  const [groups, setGroups] = useState([])
  const [loading, setLoading] = useState(true)
  const [name, setName] = useState('')
  const [error, setError] = useState(null)

  useEffect(() => {
    loadGroups()
  }, [])

  const loadGroups = async () => {
    setLoading(true)
    try {
      const res = await groupsAPI.list()
      setGroups(res.data)
    } catch (err) {
      console.error(err)
      setError('Failed to load groups')
    } finally {
      setLoading(false)
    }
  }

  const createGroup = async () => {
    if (!name.trim()) return
    setError(null)

    try {
      const res = await groupsAPI.create({ name })
      setGroups(prev => [res.data, ...prev])
      setName('')
    } catch (err) {
      console.error(err)
      setError('Failed to create group')
    }
  }

  return (
    <div>
      <div className="dash-header">
        <h2>Your Groups</h2>

        <div className="new-group">
          <input
            placeholder="New group name"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
          <button className="btn" onClick={createGroup}>
            Create
          </button>
        </div>
      </div>

      {error && <div className="error">{error}</div>}

      {loading ? (
        <div>Loading groups...</div>
      ) : (
        <div className="groups-grid">
          {groups.length === 0 ? (
            <div>No groups yet. Create one!</div>
          ) : (
            groups.map((g) => <GroupCard key={g.id} group={g} />)
          )}
        </div>
      )}
    </div>
  )
}
