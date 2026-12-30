package com.somdev.booking.doctor;

import com.somdev.booking.entity.*;
import com.somdev.booking.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DoctorController {
    private final DoctorRepository doctors;
    private final SlotRepository slots;
    private final UserRepository users;

    public record ProfileRequest(@NotBlank String specialization,
            @Min(0) int experienceYears, @NotNull @Positive BigDecimal fee) {}
    public record SlotRequest(@NotNull @Future LocalDateTime startTime,
            @NotNull @Future LocalDateTime endTime) {}
    public record DoctorView(Long id, String name, String specialization,
            int experienceYears, BigDecimal fee, boolean approved) {}
    public record SlotView(Long id, LocalDateTime startTime, LocalDateTime endTime) {}

    @PostMapping("/doctor/profile")
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorView createProfile(@Valid @RequestBody ProfileRequest r, Authentication auth) {
        if (doctors.findByUserEmail(auth.getName()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Profile already exists");
        Doctor d = new Doctor();
        d.setUser(users.findByEmail(auth.getName()).orElseThrow());
        d.setSpecialization(r.specialization());
        d.setExperienceYears(r.experienceYears());
        d.setFee(r.fee());
        return view(doctors.save(d));
    }

    @PostMapping("/doctor/slots")
    @ResponseStatus(HttpStatus.CREATED)
    public SlotView addSlot(@Valid @RequestBody SlotRequest r, Authentication auth) {
        Doctor d = doctors.findByUserEmail(auth.getName())
                .filter(Doctor::isApproved)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Doctor not approved"));
        if (!r.endTime().isAfter(r.startTime()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End must be after start");
        if (slots.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(d.getId(), r.endTime(), r.startTime()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Slot overlaps");
        Slot s = new Slot();
        s.setDoctor(d);
        s.setStartTime(r.startTime());
        s.setEndTime(r.endTime());
        return view(slots.save(s));
    }

    @GetMapping("/admin/doctors/pending")
    public List<DoctorView> pending() {
        return doctors.findByApproved(false).stream().map(this::view).toList();
    }

    @PutMapping("/admin/doctors/{id}/approve")
    public DoctorView approve(@PathVariable Long id) {
        Doctor d = find(id);
        d.setApproved(true);
        return view(doctors.save(d));
    }

    @GetMapping("/doctors")
    public List<DoctorView> search(@RequestParam(required = false) String specialization) {
        var list = specialization == null ? doctors.findByApproved(true)
                : doctors.findByApprovedTrueAndSpecializationIgnoreCase(specialization);
        return list.stream().map(this::view).toList();
    }

    @GetMapping("/doctors/{id}/slots")
    public List<SlotView> freeSlots(@PathVariable Long id) {
        if (!find(id).isApproved()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return slots.findByDoctorIdAndStatus(id, Slot.Status.AVAILABLE).stream()
                .filter(s -> s.getStartTime().isAfter(LocalDateTime.now()))
                .map(this::view).toList();
    }

    private Doctor find(Long id) {
        return doctors.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private DoctorView view(Doctor d) {
        return new DoctorView(d.getId(), d.getUser().getName(), d.getSpecialization(),
                d.getExperienceYears(), d.getFee(), d.isApproved());
    }

    private SlotView view(Slot s) {
        return new SlotView(s.getId(), s.getStartTime(), s.getEndTime());
    }
}
