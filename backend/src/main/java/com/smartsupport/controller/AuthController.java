package com.smartsupport.controller;

import com.smartsupport.dto.request.LoginRequest;
import com.smartsupport.dto.request.RegisterRequest;
import com.smartsupport.dto.response.AuthResponse;
import com.smartsupport.repository.UserRepository;
import com.smartsupport.security.JwtTokenProvider;
import com.smartsupport.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService      authService;
    private final PasswordEncoder  passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository   userRepository;

    public AuthController(AuthService authService, PasswordEncoder passwordEncoder,
                          JwtTokenProvider tokenProvider, UserRepository userRepository) {
        this.authService     = authService;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider   = tokenProvider;
        this.userRepository  = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    /** TEMPORARY - à supprimer après usage */
    @GetMapping("/hash")
    public ResponseEntity<Map<String, String>> hashPassword(@RequestParam String password) {
        return ResponseEntity.ok(Map.of(
                "password", password,
                "hash", passwordEncoder.encode(password)
        ));
    }

    /** TEMPORARY - token JWT pour n8n (admin) */
    @GetMapping("/n8n-token")
    public ResponseEntity<Map<String, String>> n8nToken() {
        String adminEmail = userRepository.findAll().stream()
                .filter(u -> u.getRole() != null && u.getRole().name().equals("ADMIN"))
                .findFirst()
                .map(u -> u.getEmail())
                .orElseThrow(() -> new IllegalStateException("Aucun admin trouvé en base"));
        String token = tokenProvider.generateTokenFromUsername(adminEmail);
        return ResponseEntity.ok(Map.of(
                "token", token,
                "type", "Bearer",
                "email", adminEmail
        ));
    }

    /** TEMPORARY - à supprimer après usage */
    @GetMapping("/test-password")
    public ResponseEntity<Map<String, Object>> testPassword() {
        String rawPassword = "admin123";
        String hash        = passwordEncoder.encode(rawPassword);
        return ResponseEntity.ok(Map.of(
                "rawPassword", rawPassword,
                "hash", hash,
                "encoderClass", passwordEncoder.getClass().getSimpleName()
        ));
    }
}
