package com.somdev.booking.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "payments") @Getter @Setter
public class Payment {
    public enum Status { CREATED, SUCCESS, FAILED, REFUNDED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Appointment appointment;
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    private Status status = Status.CREATED;
    @Column(unique = true)
    private String gatewayOrderId;
    private String gatewayPaymentId;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime paidAt;
}
