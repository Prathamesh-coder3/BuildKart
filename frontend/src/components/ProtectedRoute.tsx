import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import type { Role } from '../types'
export default function ProtectedRoute({ roles }: { roles: Role[] }) {
  const { user, loading } = useAuth()
  if (loading) return <div className="page-loader"><div className="spinner" /><span>Loading your workspace…</span></div>
  if (!user) return <Navigate to="/login" replace />
  if (!roles.includes(user.role)) return <Navigate to="/" replace />
  return <Outlet />
}
