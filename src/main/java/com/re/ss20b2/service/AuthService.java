package com.re.ss20b2.service;

import com.re.ss20b2.dto.*;

public interface AuthService {

    ApiResponse<TokenResponse> login(LoginRequest request);

    ApiResponse<TokenResponse> refresh(RefreshTokenRequest request);

    ApiResponse<String> logout(String username);
}
