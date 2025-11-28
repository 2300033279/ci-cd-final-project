import React from 'react'
import { Link } from 'react-router-dom'

export default function GroupCard({ group }) {
  return (
    <div className="group-card">
      <div className="group-info">
        <h3>{group.name}</h3>
        <div className="meta">
          {group.members?.length || 0} members
        </div>
      </div>

      <div className="group-actions">
        <Link to={`/groups/${group.id}`} className="btn small">
          Open
        </Link>
      </div>
    </div>
  )
}
