import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { api } from '../services/api'
import type { AuthResponse, Role, User } from '../types'

interface RegisterPayload { fullName: string; email: string; phone: string; password: string; accountType: 'BUYER' | 'SELLER'; businessName?: string; description?: string; businessAddress?: string; city?: string; state?: string }
interface AuthContextValue { user: User | null; loading: boolean; updateProfile: (payload: {fullName:string;phone:string}) => Promise<User>; login: (email: string, password: string) => Promise<User>; register: (payload: RegisterPayload) => Promise<User>; logout: () => void; homeForRole: (role?: Role) => string }
const AuthContext = createContext<AuthContextValue | null>(null)
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)
  useEffect(() => {
    const token = localStorage.getItem('buildkart_token')
    if (!token) { setLoading(false); return }
    api.get<User>('/auth/me').then((r) => setUser(r.data)).catch(() => { localStorage.removeItem('buildkart_token'); setUser(null) }).finally(() => setLoading(false))
  }, [])
  const complete = (data: AuthResponse) => { localStorage.setItem('buildkart_token', data.token); setUser(data.user); return data.user }
  const login = async (email: string, password: string) => complete((await api.post<AuthResponse>('/auth/login', { email, password })).data)
  const register = async (payload: RegisterPayload) => complete((await api.post<AuthResponse>('/auth/register', payload)).data)
  const updateProfile = async (payload: {fullName:string;phone:string}) => { const updated=(await api.put<User>('/auth/me',payload)).data; setUser(updated); return updated }
  const logout = () => { localStorage.removeItem('buildkart_token'); setUser(null) }
  const homeForRole = (role?: Role) => role === 'BUYER' ? '/buyer' : role === 'SELLER' ? '/seller' : role === 'ADMIN' ? '/admin' : '/login'
  const value = useMemo(() => ({ user, loading, updateProfile, login, register, logout, homeForRole }), [user, loading])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
export function useAuth() { const value = useContext(AuthContext); if (!value) throw new Error('useAuth must be used within AuthProvider'); return value }
