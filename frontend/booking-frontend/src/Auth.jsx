import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api from './api.js'

export default function Auth({ register }) {
  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [error, setError] = useState('')
  const navigate = useNavigate()

  const submit = async e => {
    e.preventDefault()
    setError('')
    try {
      if (register) await api.post('/auth/register', { ...form, role: 'PATIENT' })
      const { data } = await api.post('/auth/login', form)
      const payload = JSON.parse(atob(data.token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')))
      if (payload.role !== 'PATIENT') return setError('Abhi sirf patient screens bani hain.')
      sessionStorage.setItem('token', data.token)
      navigate('/')
    } catch (err) {
      const s = err.response?.status
      setError(s === 401 ? 'Email ya password galat hai.'
        : s === 409 ? 'Ye email pehle se registered hai.'
        : s === 400 ? 'Details check karo. Password kam se kam 8 characters ka ho.'
        : 'Server se connect nahi hua. Backend chalu hai?')
    }
  }

  const field = (key, label, type) => (
    <label className="d-block mb-3">{label}
      <input className="form-control" type={type} required minLength={key === 'password' ? 8 : undefined}
        value={form[key]} onChange={e => setForm({ ...form, [key]: e.target.value })} />
    </label>
  )

  return (
    <form className="auth mx-auto" onSubmit={submit}>
      <h1 className="h3 mb-3">{register ? 'Create account' : 'Log in'}</h1>
      {error && <div className="alert alert-danger">{error}</div>}
      {register && field('name', 'Name', 'text')}
      {field('email', 'Email', 'email')}
      {field('password', 'Password', 'password')}
      <button className="btn btn-primary w-100 mb-3">{register ? 'Create account' : 'Log in'}</button>
      <Link to={register ? '/login' : '/register'}>{register ? 'Log in instead' : 'Create a new account'}</Link>
    </form>
  )
}
