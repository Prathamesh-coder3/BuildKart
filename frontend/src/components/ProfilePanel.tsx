import { zodResolver } from '@hookform/resolvers/zod'
import { Save, UserRound } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { useAuth } from '../context/AuthContext'
import { Alert, SectionCard } from './ui'
import { errorMessage } from '../services/api'

const schema=z.object({fullName:z.string().min(2,'Enter your name.').max(120),phone:z.string().regex(/^[+0-9][0-9 ()-]{7,19}$/,'Enter a valid phone number.')})
type Values=z.infer<typeof schema>
export default function ProfilePanel(){
  const {user,updateProfile}=useAuth();const [saving,setSaving]=useState(false);const [error,setError]=useState('');const [success,setSuccess]=useState('')
  const {register,handleSubmit,reset,formState:{errors}}=useForm<Values>({resolver:zodResolver(schema),defaultValues:{fullName:user?.fullName||'',phone:user?.phone||''}})
  useEffect(()=>{if(user)reset({fullName:user.fullName,phone:user.phone})},[user,reset])
  const submit=async(v:Values)=>{setSaving(true);setError('');setSuccess('');try{await updateProfile(v);setSuccess('Your account profile has been updated.')}catch(e){setError(errorMessage(e))}finally{setSaving(false)}}
  return <SectionCard id="my-profile" title="My profile" description="Update the personal contact details associated with your account."><div className="profile-summary"><span><UserRound size={19}/></span><div><b>{user?.email}</b><small>{user?.role} ACCOUNT</small></div></div>{error&&<Alert>{error}</Alert>}{success&&<Alert kind="success">{success}</Alert>}<form className="profile-form" onSubmit={handleSubmit(submit)}><label className="field-label">Full name<input {...register('fullName')}/>{errors.fullName&&<small className="field-error">{errors.fullName.message}</small>}</label><label className="field-label">Phone number<input {...register('phone')}/>{errors.phone&&<small className="field-error">{errors.phone.message}</small>}</label><button className="button button-outline button-small" disabled={saving}>{saving?'Saving…':'Save profile'} <Save size={14}/></button></form></SectionCard>
}
