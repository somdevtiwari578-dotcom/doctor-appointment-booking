import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from './api.js'

export default function Doctors() {
  const [doctors, setDoctors] = useState(null)
  const [search, setSearch] = useState('')
  const [open, setOpen] = useState(null) // { id, slots }
  const [error, setError] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    api.get('/doctors').then(r => setDoctors(r.data)).catch(() => setError('Doctors load nahi hue.'))
  }, [])

  const showSlots = async id => {
    setError('')
    try {
      const { data } = await api.get(`/doctors/${id}/slots`)
      setOpen({ id, slots: data })
    } catch { setError('Slots load nahi hue.') }
  }

  const book = async slotId => {
    try {
      await api.post('/appointments', { slotId })
      navigate('/appointments')
    } catch {
      await showSlots(open.id)
      setError('Ye slot book nahi ho paya. Doosra slot chuno.')
    }
  }

  const list = (doctors ?? []).filter(d => d.specialization.toLowerCase().includes(search.toLowerCase()))

  return (
    <>
      <input className="form-control mb-3" placeholder="Search by specialization"
        value={search} onChange={e => setSearch(e.target.value)} />
      {error && <div className="alert alert-danger">{error}</div>}
      {doctors && list.length === 0 && <p>Koi doctor nahi mila.</p>}
      {list.map(d => (
        <div className="card mb-3" key={d.id}>
          <div className="card-body">
            <h2 className="h5">{d.name}</h2>
            <p className="mb-2">{d.specialization}, {d.experienceYears} years experience. Fee ₹{d.fee}</p>
            <button className="btn btn-primary btn-sm" onClick={() => showSlots(d.id)}>See free slots</button>
            {open?.id === d.id && (
              <div className="d-flex flex-wrap gap-2 mt-3">
                {open.slots.length === 0 && <span>Abhi koi slot khaali nahi hai.</span>}
                {open.slots.map(s => (
                  <button key={s.id} className="btn btn-outline-secondary btn-sm" onClick={() => book(s.id)}>
                    Book {new Date(s.startTime).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>
      ))}
    </>
  )
}
