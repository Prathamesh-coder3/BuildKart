import { zodResolver } from '@hookform/resolvers/zod'
import { ArrowLeft, ArrowRight, LockKeyhole, Mail } from 'lucide-react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import Brand from '../components/Brand'
import { Alert } from '../components/ui'
import { useState } from 'react'
import { errorMessage } from '../services/api'

const schema=z.object({email:z.string().email('Enter a valid email address.'),password:z.string().min(1,'Password is required.')})
type Values=z.infer<typeof schema>
export default function LoginPage(){
  const {login,user,homeForRole}=useAuth();const navigate=useNavigate();const [error,setError]=useState('');const [submitting,setSubmitting]=useState(false)
  const {register,handleSubmit,formState:{errors}}=useForm<Values>({resolver:zodResolver(schema)})
  if(user)return <Navigate to={homeForRole(user.role)} replace/>
  const submit=async(v:Values)=>{setSubmitting(true);setError('');try{const u=await login(v.email,v.password);navigate(homeForRole(u.role))}catch(e){setError(errorMessage(e))}finally{setSubmitting(false)}}
  return <div className="auth-page"><div className="auth-aside"><div className="auth-aside-content"><Brand light/><div className="eyebrow eyebrow-light">ONE PLACE FOR MATERIAL SOURCING</div><h1>Build with better information.</h1><p>Connect with local suppliers, compare offers and organise your construction material requirements.</p><div className="auth-aside-foot"><span>BUILDKART / ACCOUNT ACCESS</span><span>01 — 03</span></div></div></div><div className="auth-main"><div className="auth-form-wrap"><Link to="/" className="back-link"><ArrowLeft size={15}/> Back to home</Link><div className="auth-heading"><div className="auth-icon"><LockKeyhole size={21}/></div><div className="eyebrow">WELCOME BACK</div><h2>Log in to BuildKart</h2><p>Enter your account details to continue.</p></div>{error&&<Alert>{error}</Alert>}<form onSubmit={handleSubmit(submit)} className="form-stack"><label className="field-label">Email address<span className="input-icon"><Mail size={16}/><input type="email" autoComplete="email" placeholder="you@example.com" {...register('email')}/></span>{errors.email&&<small className="field-error">{errors.email.message}</small>}</label><label className="field-label">Password<span className="input-icon"><LockKeyhole size={16}/><input type="password" autoComplete="current-password" placeholder="Your password" {...register('password')}/></span>{errors.password&&<small className="field-error">{errors.password.message}</small>}</label><button type="submit" disabled={submitting} className="button button-primary button-full">{submitting?'Signing in…':'Log in'} <ArrowRight size={16}/></button></form><div className="auth-switch">New to BuildKart? <Link to="/register">Create an account</Link></div><div className="demo-hint"><b>Local demo access</b><span>See the README for development-only demo accounts.</span></div></div></div></div>
}
