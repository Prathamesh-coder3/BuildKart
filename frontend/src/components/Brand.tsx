import { Link } from 'react-router-dom'
export default function Brand({ light = false }: { light?: boolean }) {
  return <Link to="/" className={`brand ${light ? 'brand-light' : ''}`} aria-label="BuildKart home"><span className="brand-mark"><i /><i /><i /></span><span>Build<span>Kart</span></span></Link>
}
