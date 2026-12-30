package com.somdev.booking.repository;

import com.somdev.booking.entity.*;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientEmail(String email);
    List<Appointment> findByStatusAndSlotHeldUntilBefore(Appointment.Status status, LocalDateTime time);
}
