package com.somdev.booking.repository;

import com.somdev.booking.entity.*;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);
    Optional<Payment> findFirstByAppointmentIdOrderByIdDesc(Long appointmentId);
}
