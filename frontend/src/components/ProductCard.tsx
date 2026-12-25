import { ArrowUpRight, MapPin, Package } from 'lucide-react'
import { Link } from 'react-router-dom'
import type { Product } from '../types'
export function money(value: number) { return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(value) }
export default function ProductCard({ product }: { product: Product }) {
  return <article className="product-card"><div className="product-art"><div className="product-art-grid" /><span className="product-category">{product.categoryName}</span><Package size={38} strokeWidth={1.35} /></div><div className="product-card-body"><div className="product-meta"><span>{product.brand || 'Local supplier'}</span><span className="dot" /> <span>{product.unit}</span></div><h3><Link to={`/materials/${product.id}`}>{product.productName}</Link></h3><div className="product-seller">{product.businessName}</div><div className="product-location"><MapPin size={13} />{product.city}</div><div className="product-card-bottom"><div><strong>{money(product.price)}</strong><span> / {product.unit.toLowerCase()}</span></div><Link aria-label={`View ${product.productName}`} className="round-arrow" to={`/materials/${product.id}`}><ArrowUpRight size={17} /></Link></div></div></article>
}
