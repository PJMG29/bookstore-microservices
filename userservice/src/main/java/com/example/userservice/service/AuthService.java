package com.example.userservice.service;

import com.example.userservice.dto.AuthRequestDto;
import com.example.userservice.dto.AuthResponseDto;

public interface AuthService {
    AuthResponseDto register(AuthRequestDto request);
    AuthResponseDto login(AuthRequestDto request);
}
