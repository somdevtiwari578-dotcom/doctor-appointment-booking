# Doctor Appointment Booking System

A full stack app where patients book doctor appointments. Payment is **simulated**; no real gateway is connected.

## Features

- Register and login with JWT, passwords hashed with BCrypt
- Role-based access: Patient, Doctor, Admin
- Admin approves doctors; approved doctors add non-overlapping slots
- A booked slot is held for 10 minutes and released if unpaid (checked every minute)
- Optimistic locking (`@Version`) to stop two patients taking the same slot
- Simulated payment success/failure, cancellation and refund status
- React screens for patients (doctor and admin actions are API only)

## Tech stack

Java 17, Spring Boot, Spring Security, Spring Data JPA, MySQL, React, React Router, Axios, Bootstrap, Vite

## Run locally

You need Java 17+, MySQL and Node.js.

### Backend

1. Set the environment variables `DB_PASSWORD` and `JWT_SECRET` (at least 32 characters). Set `DB_USER` too if your MySQL user is not `root` and `application.properties` reads it.
2. Open `backend/doctor-booking` in IntelliJ and run `BookingApplication`.

The database `doctor_booking` and its tables are created automatically. The API runs on port 8080.

### Frontend

```bash
cd frontend/booking-frontend
npm install
npm run dev
```

Open http://localhost:5173.

### Create an admin

Register a normal user, run this in MySQL, then log in again:

```sql
UPDATE users SET role='ADMIN' WHERE email='your-admin@example.com';
```

## API

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | Public |
| GET | `/api/auth/me` | Logged in |
| GET | `/api/doctors`, `/api/doctors/{id}/slots` | Logged in |
| POST | `/api/doctor/profile`, `/api/doctor/slots` | Doctor |
| GET | `/api/admin/doctors/pending` | Admin |
| PUT | `/api/admin/doctors/{id}/approve` | Admin |
| POST | `/api/appointments`, `/api/appointments/{id}/pay` | Patient |
| PUT | `/api/appointments/{id}/cancel` | Patient |
| GET | `/api/appointments/my` | Patient |

## Possible improvements

- Real payment gateway with server-side signature verification
- Doctor and admin screens
- Unit tests and deployment
