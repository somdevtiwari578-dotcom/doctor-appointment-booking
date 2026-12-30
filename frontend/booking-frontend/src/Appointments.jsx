import { useEffect, useState } from 'react'
import api from './api.js'

export default function Appointments() {
  const [items, setItems] = useState(null)
  const [error, setError] = useState('')

  const load = () => api.get('/appointments/my').then(r => setItems(r.data))
    .catch(() => setError('Appointments load nahi hue.'))
  useEffect(() => { load() }, [])

  const act = async request => {
    setError('')
    try { await request() } catch { setError('Ye action nahi ho paya. Hold expire ho gaya hoga.') }
    await load()
  }
  const pay = (id, success) => act(() => api.post(`/appointments/${id}/pay`, { success }))

  return (
    <>
      <h1 className="h3 mb-3">My appointments</h1>
      {error && <div className="alert alert-danger">{error}</div>}
      {items?.length === 0 && <p>Abhi koi appointment nahi hai. Doctors page se slot book karo.</p>}
      {items?.map(a => (
        <div className="card mb-3" key={a.appointmentId}>
          <div className="card-body">
            <strong>{new Date(a.startTime).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}</strong>
            <p className="mb-2">Status: {a.status}. Payment: {a.paymentStatus}, ₹{a.amount}</p>
            <div className="d-flex flex-wrap gap-2">
              {a.status === 'PENDING' && <>
                <button className="btn btn-primary btn-sm" onClick={() => pay(a.appointmentId, true)}>Pay (test)</button>
                <button className="btn btn-outline-secondary btn-sm" onClick={() => pay(a.appointmentId, false)}>Fail payment (test)</button>
              </>}
              {(a.status === 'PENDING' || a.status === 'CONFIRMED') &&
                <button className="btn btn-outline-danger btn-sm"
                  onClick={() => act(() => api.put(`/appointments/${a.appointmentId}/cancel`))}>Cancel appointment</button>}
            </div>
          </div>
        </div>
      ))}
    </>
  )
}
