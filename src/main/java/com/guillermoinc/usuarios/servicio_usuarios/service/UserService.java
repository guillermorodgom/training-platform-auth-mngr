package com.guillermoinc.usuarios.servicio_usuarios.service;

import java.util.List;

public interface UserService {

    void createUser(String username, String rawPassword, String role);
    List<String> authenticateAndGenerateToken(String username, String rawPassword);
    String refreshToken(String token);
    String getRoleFromToken(String token);

}
