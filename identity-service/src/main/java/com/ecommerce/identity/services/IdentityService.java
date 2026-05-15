package com.ecommerce.identity.services;

//import com.ecommerce.identity.dto.AuthRequestDTO;
import com.ecommerce.identity.dto.UserRegisterDTO;
import com.ecommerce.identity.dto.UserResponseDTO;
import com.ecommerce.identity.entity.User;
import com.ecommerce.identity.exceptions.ResourceNotFoundException;
import com.ecommerce.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdentityService {

    // ¡OJO AQUÍ! Debe decir "private final"
    private final UserRepository userRepository;

    public UserResponseDTO registerUser(UserRegisterDTO registerDTO) {
        log.info("Intentando registrar usuario con email: {}", registerDTO.getEmail());

        if (userRepository.existsByEmail(registerDTO.getEmail())) {
            throw new RuntimeException("Error: El correo electrónico ya está registrado.");
        }

        User user = new User();
        BeanUtils.copyProperties(registerDTO, user);
        
        User savedUser = userRepository.save(user);
        log.info("Usuario guardado exitosamente con ID: {}", savedUser.getId());

        return mapToResponseDTO(savedUser);
    }

    public boolean validateCredentials(String email, String password) {
        log.info("Validando credenciales para: {}", email);
        
        return userRepository.findByEmail(email)
                .map(user -> user.getPassword().equals(password))
                .orElse(false);
    }

    public UserResponseDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + email));
        return mapToResponseDTO(user);
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    private UserResponseDTO mapToResponseDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        BeanUtils.copyProperties(user, dto);
        dto.setToken("JWT-SIMULADO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return dto;
    }
}