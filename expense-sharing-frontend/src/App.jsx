import React, { useContext } from 'react'
import { Routes, Route, Link } from 'react-router-dom'
import Login from './pages/Login'
import Register from './pages/Register'
import Dashboard from './pages/Dashboard'
import GroupDetails from './pages/GroupDetails'
import { AuthContext } from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'



export default function App() {
const { user, logout } = useContext(AuthContext)


return (
<div className="app-root">
<header className="topbar">
<div className="container">
<Link to="/" className="brand">Splitwise Lite</Link>
<nav>
{user ? (
<>
<Link to="/dashboard">Groups</Link>
<button className="link-btn" onClick={logout}>Logout</button>
</>
) : (
<>
<Link to="/login">Login</Link>
<Link to="/register">Register</Link>
</>
)}
</nav>
</div>
</header>


<main className="container">
<Routes>
<Route path="/" element={<Login />} />
<Route path="/login" element={<Login />} />
<Route path="/register" element={<Register />} />


<Route path="/dashboard" element={<ProtectedRoute><Dashboard/></ProtectedRoute>} />
<Route path="/groups/:id" element={<ProtectedRoute><GroupDetails/></ProtectedRoute>} />


<Route path="*" element={<div>Not Found</div>} />
</Routes>
</main>


<footer className="footer">
<div className="container">Made with ♥ — Expense Sharing App</div>
</footer>
</div>
)
}