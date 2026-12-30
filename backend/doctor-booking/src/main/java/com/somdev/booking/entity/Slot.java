package com.somdev.booking.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Getter @Setter
@Table(name = "slots", uniqueConstraints = @UniqueConstraint(columnNames = {"doctor_id", "start_time"}))
public class Slot {
    public enum Status { AVAILABLE, HELD, BOOKED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Doctor doctor;
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;
    private LocalDateTime heldUntil;
    @Version
    private Long version; // do log ek saath slot lein to ek fail hoga
}
