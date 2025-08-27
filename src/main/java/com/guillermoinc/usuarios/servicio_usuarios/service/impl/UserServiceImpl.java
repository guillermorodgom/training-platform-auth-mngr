package com.guillermoinc.usuarios.servicio_usuarios.service.impl;

import com.guillermoinc.usuarios.servicio_usuarios.entity.Usuario;
import com.guillermoinc.usuarios.servicio_usuarios.repository.UserRepository;
import com.guillermoinc.usuarios.servicio_usuarios.service.UserService;
import com.guillermoinc.usuarios.servicio_usuarios.util.JwtTokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;


    @Transactional
    public void createUser(String username, String rawPassword, String role) {
        if (!role.equalsIgnoreCase("PROFESOR") && !role.equalsIgnoreCase("ESTUDIANTE")) {
            throw new IllegalArgumentException("Rol inválido. Debe ser PROFESOR o ESTUDIANTE.");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("El usuario ya existe.");
        }

        String encodedPassword = passwordEncoder.encode(rawPassword);

        Usuario user = Usuario.builder()
                .username(username)
                .password(encodedPassword)
                .role(role)
                .build();

        userRepository.save(user);
    }

    @Override
    public List<String> authenticateAndGenerateToken(String username, String rawPassword) {
        Usuario user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("Contraseña incorrecta");
        }
        return List.of(jwtTokenUtil.generateToken(user.getUsername(), user.getRole()), user.getRole());
    }

    @Override
    public String refreshToken(String token) {
        if (!jwtTokenUtil.validateToken(token)) {
            throw new IllegalArgumentException("Token inválido o expirado");
        }
        String username = jwtTokenUtil.getUsernameFromToken(token);
        String role = jwtTokenUtil.getRoleFromToken(token);

        // Podrías validar que el usuario siga activo en DB aquí si quieres

        return jwtTokenUtil.generateToken(username, role);
    }

    @Override
    public String getRoleFromToken(String token) {
        return "";
    }
}
