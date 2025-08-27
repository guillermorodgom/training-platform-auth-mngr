package com.guillermoinc.usuarios.servicio_usuarios.controller;


import com.guillermoinc.usuarios.servicio_usuarios.dto.CreateUserRequest;
import com.guillermoinc.usuarios.servicio_usuarios.dto.LoginRequest;
import com.guillermoinc.usuarios.servicio_usuarios.dto.LoginResponse;
import com.guillermoinc.usuarios.servicio_usuarios.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor

@Validated
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            userService.createUser(request.getUsername(), request.getPassword(), request.getRole());
            return ResponseEntity.status(HttpStatus.CREATED).body("Usuario creado exitosamente");
        } catch (IllegalArgumentException e) {
            // Por ejemplo, rol inválido o usuario ya existe
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            List<String> data = userService.authenticateAndGenerateToken(request.getUsername(), request.getPassword());
            return ResponseEntity.ok(new LoginResponse(data.get(0), data.get(1)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales inválidas");
        }
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Token no proporcionado o mal formado");
        }

        String token = authorizationHeader.substring(7);

        try {
            String newToken = userService.refreshToken(token);
            return ResponseEntity.ok(new LoginResponse(newToken, userService.getRoleFromToken(token)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }
}