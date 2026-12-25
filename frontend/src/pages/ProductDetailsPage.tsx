import { ArrowLeft, MapPin, Package, ShieldCheck } from 'lucide-react'
import { Link, useParams } from 'react-router-dom'
import { useEffect, useState } from 'react'
import { Alert, Loading } from '../components/ui'
import { money } from '../components/ProductCard'
import { api, errorMessage } from '../services/api'
import type { Product } from '../types'
export default function ProductDetailsPage() {
  const {id}=useParams(); const [product,setProduct]=useState<Product|null>(null); const [error,setError]=useState(''); const [loading,setLoading]=useState(true)
  useEffect(()=>{api.get<Product>(`/products/${id}`).then(r=>setProduct(r.data)).catch(e=>setError(errorMessage(e))).finally(()=>setLoading(false))},[id])
  if(loading)return <div className="container detail-page"><Loading label="Loading product details…"/></div>
  if(error||!product)return <div className="container detail-page"><Alert>{error||'Product not found.'}</Alert><Link to="/materials" className="text-link"><ArrowLeft size={16}/> Back to materials</Link></div>
  return <div className="container detail-page"><Link to="/materials" className="back-link"><ArrowLeft size={16}/> Back to catalogue</Link><div className="detail-grid"><div className="detail-art"><div className="detail-art-grid"/><Package size={76} strokeWidth={1.15}/><span>{product.categoryName}</span></div><div className="detail-copy"><div className="eyebrow">{product.categoryName} / PRODUCT DETAILS</div><h1>{product.productName}</h1><p className="detail-brand">{product.brand||'Independent supplier listing'}</p><div className="detail-price">{money(product.price)} <small>/ {product.unit.toLowerCase()}</small></div><div className="detail-facts"><span><MapPin size={16}/>{product.city}</span><span><Package size={16}/>{product.quantity} {product.unit} available</span></div><p className="detail-description">{product.description}</p><div className="supplier-box"><div className="supplier-mark">{product.businessName.slice(0,1).toUpperCase()}</div><div><small>SUPPLIED BY</small><b>{product.businessName}</b><span>{product.sellerName}</span></div><ShieldCheck size={19}/></div><div className="detail-note">Prices and stock are provided by the supplier and may change. Contact the seller through a quotation request before making purchase arrangements.</div><Link className="button button-primary" to="/login">Sign in to request a quote</Link></div></div></div>
}
