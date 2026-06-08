package com.example.liga1pro.controller;

import com.example.liga1pro.model.Usuario;
import com.example.liga1pro.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        if (email == null || password == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email y contraseña son requeridos");
        }

        Usuario usuario = usuarioService.obtenerUsuarioPorEmail(email);
        if (usuario == null || !password.equals(usuario.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales inválidas");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("token", "fake-jwt-token");
        response.put("user", Map.of(
            "email", usuario.getEmail(),
            "nombreCompleto", usuario.getNombreCompleto()
        ));

        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody Map<String, String> usuarioData) {
        String nombre = usuarioData.get("nombre");
        String email = usuarioData.get("email");
        String password = usuarioData.get("password");

        if (email == null || password == null || nombre == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Nombre, email y contraseña son requeridos");
        }

        if (usuarioService.obtenerUsuarioPorEmail(email) != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("El correo ya está registrado");
        }

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombreCompleto(nombre);
        nuevoUsuario.setEmail(email);
        nuevoUsuario.setPassword(password);
        nuevoUsuario.setActivo(true);

        usuarioService.crearUsuario(nuevoUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body("Usuario creado");
    }
}
