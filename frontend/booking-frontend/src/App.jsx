import { Link, Navigate, Route, Routes, useNavigate } from 'react-router-dom'
import Auth from './Auth.jsx'
import Doctors from './Doctors.jsx'
import Appointments from './Appointments.jsx'

const Private = ({ children }) =>
  sessionStorage.getItem('token') ? children : <Navigate to="/login" replace />

export default function App() {
  const navigate = useNavigate()
  const loggedIn = !!sessionStorage.getItem('token')
  const logout = () => { sessionStorage.clear(); navigate('/login') }

  return (
    <>
      <nav className="navbar navbar-dark mb-4">
        <div className="container">
          <Link className="navbar-brand" to="/">Doctor Booking</Link>
          {loggedIn && (
            <div className="d-flex gap-2">
              <Link className="btn btn-outline-light btn-sm" to="/">Doctors</Link>
              <Link className="btn btn-outline-light btn-sm" to="/appointments">My appointments</Link>
              <button className="btn btn-light btn-sm" onClick={logout}>Log out</button>
            </div>
          )}
        </div>
      </nav>
      <main className="container pb-5">
        <Routes>
          <Route path="/login" element={<Auth key="login" />} />
          <Route path="/register" element={<Auth key="register" register />} />
          <Route path="/" element={<Private><Doctors /></Private>} />
          <Route path="/appointments" element={<Private><Appointments /></Private>} />
        </Routes>
      </main>
    </>
  )
}
