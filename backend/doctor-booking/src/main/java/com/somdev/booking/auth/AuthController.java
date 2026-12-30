package com.somdev.booking.auth;

import com.somdev.booking.entity.User;
import com.somdev.booking.repository.UserRepository;
import com.somdev.booking.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public record RegisterRequest(@NotBlank String name, @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 64) String password,
            @NotNull User.Role role, String phone) {}

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegisterRequest r) {
        if (r.role() == User.Role.ADMIN)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if (users.findByEmail(r.email()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        User u = new User();
        u.setName(r.name());
        u.setEmail(r.email());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRole(r.role());
        u.setPhone(r.phone());
        users.save(u);
        return Map.of("message", "Registered");
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest r) {
        User u = users.findByEmail(r.email())
                .filter(x -> encoder.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return Map.of("token", jwt.create(u));
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        return Map.of("email", auth.getName(), "authorities", auth.getAuthorities());
    }
}
