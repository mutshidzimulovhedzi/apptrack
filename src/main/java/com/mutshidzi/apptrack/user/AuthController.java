package com.mutshidzi.apptrack.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

/**
 * Sign-up and "who am I" endpoints.
 * Logging in and out is handled by Spring Security (see SecurityConfig):
 *   POST /api/auth/login   (form fields: email, password)
 *   POST /api/auth/logout
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** What the sign-up form sends. */
    public record RegisterRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters") String password) {
    }

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "An account with this email already exists"));
        }
        AppUser user = new AppUser(email, request.name().trim(), passwordEncoder.encode(request.password()));
        users.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("email", user.getEmail(), "name", user.getName()));
    }

    /** The logged-in user. Returns 401 (via SecurityConfig) when nobody is logged in. */
    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> me(Principal principal) {
        return users.findByEmailIgnoreCase(principal.getName())
                .map(u -> ResponseEntity.ok(Map.of("email", u.getEmail(), "name", u.getName())))
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}
