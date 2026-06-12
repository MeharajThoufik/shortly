package com.shotly.service;

import com.shotly.dto.LoginRequestDTO;
import com.shotly.dto.UserRequestDTO;
import com.shotly.dto.UserResponseDTO;
import com.shotly.entity.User;
import com.shotly.exception.UserAlreadyRegistered;
import com.shotly.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public UserResponseDTO register(UserRequestDTO request) {
        User existingUser = userRepository.findByEmail(request.getEmail())
                .orElse(null);
        if (existingUser != null) {
            throw new UserAlreadyRegistered(request.getEmail());
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User saved = userRepository.save(user);
        return toDTO(saved);
    }

    public String login(LoginRequestDTO request) {
        // 1. Authenticate — throws exception if wrong credentials

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        // 2. Generate and return token
        return jwtService.generateToken(request.getEmail());
    }

    private UserResponseDTO toDTO(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        return dto;
    }
}
