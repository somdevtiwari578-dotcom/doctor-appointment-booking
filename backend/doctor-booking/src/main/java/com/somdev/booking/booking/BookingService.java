package com.somdev.booking.booking;

import com.somdev.booking.entity.*;
import com.somdev.booking.repository.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
@RequiredArgsConstructor
public class BookingService {
    private final AppointmentRepository appointments;
    private final PaymentRepository payments;
    private final SlotRepository slots;
    private final UserRepository users;

    public record View(Long appointmentId, String status, LocalDateTime startTime,
            String paymentStatus, java.math.BigDecimal amount) {}

    public View book(Long slotId, String email) {
        Slot slot = slots.findById(slotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (slot.getStatus() != Slot.Status.AVAILABLE || !slot.getStartTime().isAfter(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Slot not available");
        slot.setStatus(Slot.Status.HELD);
        slot.setHeldUntil(LocalDateTime.now().plusMinutes(10));

        Appointment a = new Appointment();
        a.setPatient(users.findByEmail(email).orElseThrow());
        a.setSlot(slot);
        appointments.save(a);
        return view(a, newPayment(a));
    }

    // Fake gateway: success ya fail request se aata hai
    public View pay(Long id, boolean success, String email) {
        Appointment a = mine(id, email);
        Slot slot = a.getSlot();
        if (a.getStatus() != Appointment.Status.PENDING || slot.getHeldUntil().isBefore(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment not allowed");
        Payment p = latest(a);
        if (p.getStatus() == Payment.Status.FAILED) p = newPayment(a); // retry

        if (success) {
            p.setStatus(Payment.Status.SUCCESS);
            p.setPaidAt(LocalDateTime.now());
            p.setGatewayPaymentId("FAKEPAY-" + UUID.randomUUID());
            a.setStatus(Appointment.Status.CONFIRMED);
            slot.setStatus(Slot.Status.BOOKED);
            slot.setHeldUntil(null);
        } else {
            p.setStatus(Payment.Status.FAILED);
        }
        return view(a, p);
    }

    public View cancel(Long id, String email) {
        Appointment a = mine(id, email);
        boolean active = a.getStatus() == Appointment.Status.PENDING
                || a.getStatus() == Appointment.Status.CONFIRMED;
        if (!active || !a.getSlot().getStartTime().isAfter(LocalDateTime.now()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot cancel");
        Payment p = latest(a);
        if (p.getStatus() == Payment.Status.SUCCESS) p.setStatus(Payment.Status.REFUNDED);
        release(a);
        return view(a, p);
    }

    @Transactional(readOnly = true)
    public List<View> myAppointments(String email) {
        return appointments.findByPatientEmail(email).stream().map(a -> view(a, latest(a))).toList();
    }

    @Scheduled(fixedDelay = 60_000)
    public void expireHolds() {
        appointments.findByStatusAndSlotHeldUntilBefore(Appointment.Status.PENDING, LocalDateTime.now())
                .forEach(this::release);
    }

    private void release(Appointment a) {
        a.setStatus(Appointment.Status.CANCELLED);
        a.getSlot().setStatus(Slot.Status.AVAILABLE);
        a.getSlot().setHeldUntil(null);
    }

    private Appointment mine(Long id, String email) {
        return appointments.findById(id)
                .filter(a -> a.getPatient().getEmail().equals(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Payment newPayment(Appointment a) {
        Payment p = new Payment();
        p.setAppointment(a);
        p.setAmount(a.getSlot().getDoctor().getFee()); // amount hamesha backend se
        p.setGatewayOrderId("FAKE-" + UUID.randomUUID());
        return payments.save(p);
    }

    private Payment latest(Appointment a) {
        return payments.findFirstByAppointmentIdOrderByIdDesc(a.getId()).orElseThrow();
    }

    private View view(Appointment a, Payment p) {
        return new View(a.getId(), a.getStatus().name(), a.getSlot().getStartTime(),
                p.getStatus().name(), p.getAmount());
    }
}
