import { Navigate, Route, Routes } from 'react-router-dom'
import SiteLayout from './components/SiteLayout'
import ProtectedRoute from './components/ProtectedRoute'
import HomePage from './pages/HomePage'
import CataloguePage from './pages/CataloguePage'
import ProductDetailsPage from './pages/ProductDetailsPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import AboutPage from './pages/AboutPage'
import ContactPage from './pages/ContactPage'
import BuyerDashboard from './pages/BuyerDashboard'
import SellerDashboard from './pages/SellerDashboard'
import AdminDashboard from './pages/AdminDashboard'
import { useAuth } from './context/AuthContext'
import type { Role } from './types'

function DashboardRedirect() { const { user, homeForRole } = useAuth(); return <Navigate to={homeForRole(user?.role)} replace /> }
function RoleRoutes({ roles }: { roles: Role[] }) { return <ProtectedRoute roles={roles} /> }
export default function App() {
  return <Routes><Route element={<SiteLayout />}>
    <Route index element={<HomePage />} /><Route path="materials" element={<CataloguePage />} /><Route path="materials/:id" element={<ProductDetailsPage />} />
    <Route path="about" element={<AboutPage />} /><Route path="contact" element={<ContactPage />} /><Route path="login" element={<LoginPage />} /><Route path="register" element={<RegisterPage />} />
    <Route element={<RoleRoutes roles={['BUYER']} />}><Route path="buyer" element={<BuyerDashboard />} /></Route>
    <Route element={<RoleRoutes roles={['SELLER']} />}><Route path="seller" element={<SellerDashboard />} /></Route>
    <Route element={<RoleRoutes roles={['ADMIN']} />}><Route path="admin" element={<AdminDashboard />} /></Route>
    <Route path="dashboard" element={<DashboardRedirect />} /><Route path="*" element={<Navigate to="/" replace />} />
  </Route></Routes>
}
