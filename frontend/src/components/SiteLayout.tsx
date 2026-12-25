import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { ArrowRight, Menu, PackageSearch, ShieldCheck, X } from 'lucide-react'
import { useState } from 'react'
import Brand from './Brand'
import { useAuth } from '../context/AuthContext'

export default function SiteLayout() {
  const { user, logout, homeForRole } = useAuth()
  const [menuOpen, setMenuOpen] = useState(false)
  const navigate = useNavigate()
  const signOut = () => { logout(); setMenuOpen(false); navigate('/') }
  return <div className="site-shell">
    <header className="site-header"><div className="container nav-wrap"><Brand /><button className="mobile-menu" onClick={() => setMenuOpen(!menuOpen)} aria-label="Toggle menu">{menuOpen ? <X /> : <Menu />}</button>
      <nav className={`main-nav ${menuOpen ? 'nav-open' : ''}`}>
        <NavLink to="/materials" onClick={() => setMenuOpen(false)}>Materials</NavLink><NavLink to="/about" onClick={() => setMenuOpen(false)}>About</NavLink><NavLink to="/contact" onClick={() => setMenuOpen(false)}>Contact</NavLink>
        {user ? <><Link className="nav-dashboard" to={homeForRole(user.role)} onClick={() => setMenuOpen(false)}>My workspace <ArrowRight size={15} /></Link><button className="nav-logout" onClick={signOut}>Sign out</button></> : <><Link to="/login" className="nav-login" onClick={() => setMenuOpen(false)}>Log in</Link><Link to="/register" className="button button-primary button-small" onClick={() => setMenuOpen(false)}>Create account</Link></>}
      </nav></div></header>
    <main><Outlet /></main>
    <footer className="site-footer"><div className="container footer-main"><div><Brand light /><p>Local materials. Clear quotations. Better building decisions.</p></div><div className="footer-links"><Link to="/materials"><PackageSearch size={15} /> Browse materials</Link><Link to="/about"><ShieldCheck size={15} /> How BuildKart works</Link><Link to="/contact">Contact support</Link></div><div className="footer-note">BuildKart is an independent marketplace demo. Accepting a quotation is not a payment or confirmed purchase.</div></div><div className="container footer-bottom"><span>© {new Date().getFullYear()} BuildKart</span><span>Built for better construction sourcing.</span></div></footer>
  </div>
}
