package com.ecommerce.identity.controller;

import com.ecommerce.identity.dto.AuthRequestDTO;
import com.ecommerce.identity.dto.UserRegisterDTO;
import com.ecommerce.identity.dto.UserResponseDTO;
import com.ecommerce.identity.services.IdentityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/identity")
@RequiredArgsConstructor
public class IdentityController {

    private final IdentityService identityService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> registerUser(@Valid @RequestBody UserRegisterDTO requestDTO) {
        return new ResponseEntity<>(identityService.registerUser(requestDTO), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@Valid @RequestBody AuthRequestDTO requestDTO) {
        boolean isValid = identityService.validateCredentials(requestDTO.getEmail(), requestDTO.getPassword());
        if (isValid) {
            return ResponseEntity.ok("Login exitoso. Bienvenido " + requestDTO.getEmail());
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales incorrectas");
        }
    }

    @GetMapping("/user/{email}")
    public ResponseEntity<UserResponseDTO> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(identityService.getUserByEmail(email));
    }
    
    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        return ResponseEntity.ok(identityService.getAllUsers());
    }
}