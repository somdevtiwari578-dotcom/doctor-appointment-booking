package com.somdev.booking.repository;

import com.somdev.booking.entity.Doctor;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByUserEmail(String email);
    List<Doctor> findByApproved(boolean approved);
    List<Doctor> findByApprovedTrueAndSpecializationIgnoreCase(String specialization);
}
