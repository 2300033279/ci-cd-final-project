package com.klu.controller;

import com.klu.config.JwtUtil;
import com.klu.dto.*;
import com.klu.model.User;
import com.klu.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")   // 🚀 MUST MATCH FRONTEND
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authManager;

    public AuthController(UserService userService, JwtUtil jwtUtil, AuthenticationManager authManager) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.authManager = authManager;
    }

    // ----------------------------------------------------
    // REGISTER
    // ----------------------------------------------------
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest req) {
        User created = userService.register(req.getName(), req.getEmail(), req.getPassword());

        String token = jwtUtil.generateToken(created.getEmail());
        UserDto dto = new UserDto(created.getId(), created.getName(), created.getEmail());

        return ResponseEntity.ok(new AuthResponse(token, dto));
    }

    // ----------------------------------------------------
    // LOGIN
    // ----------------------------------------------------
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest req) {

        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );

        String email = auth.getName();
        String token = jwtUtil.generateToken(email);

        User u = userService.findByEmail(email);
        UserDto dto = new UserDto(u.getId(), u.getName(), u.getEmail());

        return ResponseEntity.ok(new AuthResponse(token, dto));
    }

    // ----------------------------------------------------
    // ME
    // ----------------------------------------------------
    @GetMapping("/me")
    public ResponseEntity<UserDto> me(Principal principal, HttpServletRequest request) {

        String email = null;

        if (principal != null) {
            email = principal.getName();
        } else {
            String header = request.getHeader("Authorization");
            if (header != null && header.startsWith("Bearer ")) {
                email = jwtUtil.extractUsername(header.substring(7));
            }
        }

        if (email == null) return ResponseEntity.status(401).build();

        User u = userService.findByEmail(email);
        if (u == null) return ResponseEntity.status(404).build();

        UserDto dto = new UserDto(u.getId(), u.getName(), u.getEmail());
        return ResponseEntity.ok(dto);
    }
}
