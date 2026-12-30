package com.somdev.booking.booking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService service;

    public record BookRequest(@NotNull Long slotId) {}
    public record PayRequest(@NotNull Boolean success) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingService.View book(@Valid @RequestBody BookRequest r, Authentication auth) {
        return service.book(r.slotId(), auth.getName());
    }

    @PostMapping("/{id}/pay")
    public BookingService.View pay(@PathVariable Long id, @Valid @RequestBody PayRequest r, Authentication auth) {
        return service.pay(id, r.success(), auth.getName());
    }

    @PutMapping("/{id}/cancel")
    public BookingService.View cancel(@PathVariable Long id, Authentication auth) {
        return service.cancel(id, auth.getName());
    }

    @GetMapping("/my")
    public List<BookingService.View> my(Authentication auth) {
        return service.myAppointments(auth.getName());
    }

    // Do log ek saath same slot lein to doosre ko 409
    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public void conflict() {}
}
