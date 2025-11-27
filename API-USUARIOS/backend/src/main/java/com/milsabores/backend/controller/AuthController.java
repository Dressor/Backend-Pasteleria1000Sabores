package com.milsabores.backend.controller;

import com.milsabores.backend.model.Role;
import com.milsabores.backend.model.User;
import com.milsabores.backend.repository.UserRepository;
import com.milsabores.backend.security.JwtUtil;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil,
                          AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    record RegisterRequest(
            String nombre,
            String email,
            String password,
            String rut,
            String fechaNacimiento,
            String celular,
            String direccion,
            Boolean admin
    ) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {

        if (userRepository.existsByEmail(req.email())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email ya registrado"));
        }

        User u = new User();
        u.setNombre(req.nombre());
        u.setEmail(req.email());
        u.setPassword(passwordEncoder.encode(req.password()));
        u.setRut(req.rut());

        if (req.fechaNacimiento() != null && !req.fechaNacimiento().isBlank())
            u.setFechaNacimiento(LocalDate.parse(req.fechaNacimiento()));

        u.setCelular(req.celular());
        u.setDireccion(req.direccion());

        // SI PIDE ADMIN, SE LO DAMOS
        if (req.admin() != null && req.admin())
            u.setRoles(Set.of(Role.ROLE_ADMIN, Role.ROLE_USER));
        else
            u.setRoles(Set.of(Role.ROLE_USER));

        userRepository.save(u);

        return ResponseEntity.ok(Map.of("message", "Usuario registrado"));
    }

    record LoginRequest(String email, String password) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.email(), req.password())
            );

            User u = userRepository.findByEmail(req.email()).get();

            String token = jwtUtil.generateToken(
                    u.getEmail(),
                    u.getRoles().stream().map(Enum::name).collect(java.util.stream.Collectors.toSet())
            );

            return ResponseEntity.ok(Map.of("accessToken", token));

        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales inválidas"));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader("Authorization") String header) {

        if (header == null || !header.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(Map.of("error", "Token faltante"));
        }

        String token = header.substring(7);

        if (!jwtUtil.validateToken(token)) {
            return ResponseEntity.status(401).body(Map.of("error", "Token inválido"));
        }

        String email = jwtUtil.getSubject(token);

        return userRepository.findByEmail(email)
                .map(u -> Map.of(
                        "id", u.getId(),
                        "nombre", u.getNombre(),
                        "email", u.getEmail(),
                        "roles", u.getRoles()
                ))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).body(Map.of("error", "Usuario no encontrado")));
    }
}
