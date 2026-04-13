package com.lab.userauth.controller;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lab.userauth.model.User;
import com.lab.userauth.service.UserService;
 
@RestController
@RequestMapping("/api")
public class AuthController {
 
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
 
    public AuthController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }
 
    // POST /api/register — Хэрэглэгч бүртгэх
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
 
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Username болон password заавал шаардлагатай"));
        }
 
        try {
            User registered = userService.registerUser(username, password);
            return ResponseEntity.ok(Map.of(
                "message", "Бүртгэл амжилттай!",
                "username", registered.getUsername()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", e.getMessage()));
        }
    }
 
    // POST /api/login — Нэвтрэх
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
 
        if (username == null || password == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Username болон password шаардлагатай"));
        }
 
        try {
            Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );
 
            return ResponseEntity.ok(Map.of(
                "message", "Нэвтрэлт амжилттай!",
                "username", auth.getName()
            ));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Нэр эсвэл нууц үг буруу байна"));
        }
    }
}
