package com.gastrotech.restoreserve.service;

import com.gastrotech.restoreserve.config.JwtService;
import com.gastrotech.restoreserve.dto.*;
import com.gastrotech.restoreserve.entity.AppUser;
import com.gastrotech.restoreserve.entity.AppUser.Role;
import com.gastrotech.restoreserve.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponseDTO login(AuthRequestDTO dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.username(), dto.password())
        );
        String token = jwtService.generateToken(dto.username());
        return new AuthResponseDTO(token);
    }

    public AuthResponseDTO register(AuthRequestDTO dto) {
        if (userRepository.existsByUsername(dto.username())) {
            throw new IllegalArgumentException("El usuario ya existe");
        }
        AppUser user = new AppUser();
        user.setUsername(dto.username());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setRole(Role.ROLE_USER);
        userRepository.save(user);

        return new AuthResponseDTO(jwtService.generateToken(dto.username()));
    }
}