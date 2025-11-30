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

    // ---------------- REGISTER USER ---------------------
    record RegisterRequest(
            String nombre,
            String email,
            String password,
            String rut,
            String fechaNacimiento,
            String celular,
            String direccion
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

        if (req.fechaNacimiento() != null && !req.fechaNacimiento().isBlank()) {
            u.setFechaNacimiento(LocalDate.parse(req.fechaNacimiento()));
        }

        u.setCelular(req.celular());
        u.setDireccion(req.direccion());
        u.setRoles(Set.of(Role.ROLE_USER));

        userRepository.save(u);

        return ResponseEntity.ok(Map.of("message", "Usuario registrado"));
    }

    // ---------------- REGISTER ADMIN ---------------------
    @PostMapping("/register-admin")
    public ResponseEntity<?> registerAdmin(@RequestBody RegisterRequest req) {

        if (userRepository.existsByEmail(req.email())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email ya registrado"));
        }

        User u = new User();
        u.setNombre(req.nombre());
        u.setEmail(req.email());
        u.setPassword(passwordEncoder.encode(req.password()));
        u.setRut(req.rut());

        if (req.fechaNacimiento() != null && !req.fechaNacimiento().isBlank()) {
            u.setFechaNacimiento(LocalDate.parse(req.fechaNacimiento()));
        }

        u.setCelular(req.celular());
        u.setDireccion(req.direccion());
        u.setRoles(Set.of(Role.ROLE_ADMIN)); // ADMIN

        userRepository.save(u);

        return ResponseEntity.ok(Map.of("message", "Admin creado"));
    }

    // ---------------- LOGIN ---------------------
    record LoginRequest(String email, String password) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.email(), req.password())
            );

            User user = userRepository.findByEmail(req.email()).orElseThrow();

            String token = jwtUtil.generateToken(
                    user.getEmail(),
                    user.getRoles().stream().map(Enum::name).collect(java.util.stream.Collectors.toSet())
            );

            return ResponseEntity.ok(Map.of("accessToken", token));

        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales inválidas"));
        }
    }

    // ---------------- /me ---------------------
    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(name = "Authorization", required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(Map.of("error", "Token faltante"));
        }

        String token = authHeader.substring(7);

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
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Usuario no encontrado")));
    }
    // ---------------- UPDATE USER ---------------------
    record UpdateRequest(
            String nombre,
            String celular,
            String direccion,
            String fechaNacimiento
    ) {}

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader,
            @RequestBody UpdateRequest req
    ) {
        if (!authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(Map.of("error", "Token faltante"));
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return ResponseEntity.status(401).body(Map.of("error", "Token inválido"));
        }

        String emailToken = jwtUtil.getSubject(token);

        User loggedUser = userRepository.findByEmail(emailToken).orElseThrow();
        User userToUpdate = userRepository.findById(id).orElse(null);

        if (userToUpdate == null) {
            return ResponseEntity.status(404).body(Map.of("error", "Usuario no encontrado"));
        }

        // Solo Admin o el mismo usuario
        boolean isAdmin = loggedUser.getRoles().contains(Role.ROLE_ADMIN);
        boolean isOwner = loggedUser.getId().equals(id);

        if (!isAdmin && !isOwner) {
            return ResponseEntity.status(403).body(Map.of("error", "No autorizado"));
        }

        if (req.nombre() != null) userToUpdate.setNombre(req.nombre());
        if (req.celular() != null) userToUpdate.setCelular(req.celular());
        if (req.direccion() != null) userToUpdate.setDireccion(req.direccion());
        if (req.fechaNacimiento() != null && !req.fechaNacimiento().isBlank()) {
            userToUpdate.setFechaNacimiento(LocalDate.parse(req.fechaNacimiento()));
        }

        userRepository.save(userToUpdate);

        return ResponseEntity.ok(Map.of("message", "Usuario actualizado"));
    }


}
