package com.example.userservice.service;

import com.example.userservice.dto.AuthRequestDto;
import com.example.userservice.dto.AuthResponseDto;
import com.example.userservice.entity.AppUser;
import com.example.userservice.exception.DuplicateResourceException;
import com.example.userservice.repository.AppUserRepository;
import com.example.userservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponseDto register(AuthRequestDto request) {
        appUserRepository.findByUsername(request.getUsername()).ifPresent(existing -> {
            throw new DuplicateResourceException(
                    "Username '" + request.getUsername() + "' is already taken");
        });

        AppUser user = AppUser.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .build();

        AppUser saved = appUserRepository.save(user);
        String token = jwtService.generateToken(saved.getUsername(), saved.getRole());

        return AuthResponseDto.builder()
                .token(token).username(saved.getUsername()).role(saved.getRole())
                .build();
    }

    @Override
    public AuthResponseDto login(AuthRequestDto request) {
        AppUser user = appUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole());

        return AuthResponseDto.builder()
                .token(token).username(user.getUsername()).role(user.getRole())
                .build();
    }
}
