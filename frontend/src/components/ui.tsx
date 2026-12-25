import { AlertCircle, CheckCircle2, LoaderCircle, type LucideIcon } from 'lucide-react'
import type { ReactNode } from 'react'

export function PageHeading({ eyebrow, title, description, action }: { eyebrow?: string; title: string; description?: string; action?: ReactNode }) {
  return <div className="page-heading"><div>{eyebrow && <div className="eyebrow">{eyebrow}</div>}<h1>{title}</h1>{description && <p>{description}</p>}</div>{action && <div className="heading-action">{action}</div>}</div>
}
export function StatCard({ label, value, hint, icon: Icon }: { label: string; value: number | string; hint?: string; icon: LucideIcon }) {
  return <div className="stat-card"><span className="stat-icon"><Icon size={19} /></span><div><div className="stat-label">{label}</div><div className="stat-value">{value}</div>{hint && <div className="stat-hint">{hint}</div>}</div></div>
}
export function StatusPill({ value }: { value: string }) { return <span className={`status-pill status-${value.toLowerCase()}`}>{value.replaceAll('_', ' ')}</span> }
export function Alert({ children, kind = 'error' }: { children: ReactNode; kind?: 'error' | 'success' | 'info' }) { const Icon = kind === 'success' ? CheckCircle2 : AlertCircle; return <div className={`alert alert-${kind}`} role="status"><Icon size={17} />{children}</div> }
export function Loading({ label = 'Loading…' }: { label?: string }) { return <div className="loading-inline"><LoaderCircle size={18} className="spin" />{label}</div> }
export function EmptyState({ title, description, icon: Icon }: { title: string; description: string; icon: LucideIcon }) { return <div className="empty-state"><span><Icon size={25} /></span><h3>{title}</h3><p>{description}</p></div> }
export function SectionCard({ title, description, action, children, id }: { title: string; description?: string; action?: ReactNode; children: ReactNode; id?: string }) {
  return <section className="section-card" id={id}><div className="section-card-header"><div><h2>{title}</h2>{description && <p>{description}</p>}</div>{action}</div>{children}</section>
}
