package com.pool.controller;

import com.pool.entity.AppUser;
import com.pool.exception.ConflictException;
import com.pool.repository.AppUserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AccountController {

    public record PasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 64) String newPassword) {
    }

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public AccountController(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @GetMapping("/me")
    public Map<String, Object> me(Principal principal) {
        AppUser u = users.findByUsername(principal.getName()).orElseThrow();
        return Map.of("name", u.getDisplayName(), "role", u.getRole(),
                "mustChangePassword", u.isMustChangePassword());
    }

    @PostMapping("/change-password")
    public Map<String, String> change(@Valid @RequestBody PasswordRequest request,
                                      Principal principal) {
        AppUser u = users.findByUsername(principal.getName()).orElseThrow();
        if (!encoder.matches(request.currentPassword(), u.getPasswordHash())) {
            throw new ConflictException("Current password is wrong");
        }
        if (request.currentPassword().equals(request.newPassword())) {
            throw new ConflictException("Choose a different password");
        }
        u.setPasswordHash(encoder.encode(request.newPassword()));
        u.setMustChangePassword(false);
        users.save(u);
        return Map.of("status", "ok");
    }
}