package com.re.ss20b2.service;

import com.re.ss20b2.dto.*;
import com.re.ss20b2.entity.Account;
import com.re.ss20b2.entity.TokenSession;
import com.re.ss20b2.repository.TokenSessionRepository;
import com.re.ss20b2.security.CustomUserDetailsService;
import com.re.ss20b2.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;

    private final CustomUserDetailsService userDetailsService;

    private final JwtService jwtService;

    private final TokenSessionRepository tokenSessionRepository;

    @Value("${jwt.refresh-expiration}")
    private Long refreshExpiration;

    @Override
    public ApiResponse<TokenResponse> login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Account account = userDetailsService.loadAccountByUsername(request.getUsername());

        String accessToken = jwtService.generateAccessToken(
                account.getUsername(),
                account.getRoles().stream().toList()
        );

        String refreshToken = jwtService.generateRefreshToken(account.getUsername());

        TokenSession tokenSession = TokenSession.builder()
                .accessTokenValue(accessToken)
                .refreshTokenValue(refreshToken)
                .isRevoked(false)
                .isExpired(false)
                .refreshExpiryDate(Instant.now().plusMillis(refreshExpiration))
                .account(account)
                .build();

        tokenSessionRepository.save(tokenSession);

        return new ApiResponse<>(
                true,
                "Đăng nhập thành công",
                new TokenResponse(accessToken, refreshToken, "Bearer"),
                HttpStatus.OK
        );
    }

    @Override
    public ApiResponse<TokenResponse> refresh(RefreshTokenRequest request) {

        TokenSession tokenSession = tokenSessionRepository
                .findByRefreshTokenValue(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh Token không tồn tại"));

        if (Boolean.TRUE.equals(tokenSession.getIsRevoked())
                || Boolean.TRUE.equals(tokenSession.getIsExpired())) {
            throw new RuntimeException("Refresh Token đã bị thu hồi hoặc hết hạn");
        }

        if (tokenSession.getRefreshExpiryDate().isBefore(Instant.now())) {
            tokenSession.setIsExpired(true);
            tokenSessionRepository.save(tokenSession);
            throw new RuntimeException("Refresh Token đã hết hạn");
        }

        Account account = tokenSession.getAccount();

        String newAccessToken = jwtService.generateAccessToken(
                account.getUsername(),
                account.getRoles().stream().toList()
        );

        tokenSession.setAccessTokenValue(newAccessToken);
        tokenSessionRepository.save(tokenSession);

        return new ApiResponse<>(
                true,
                "Cấp lại Access Token thành công",
                new TokenResponse(
                        newAccessToken,
                        tokenSession.getRefreshTokenValue(),
                        "Bearer"
                ),
                HttpStatus.OK
        );
    }

    @Override
    @Transactional
    public ApiResponse<String> logout(String username) {

        Account account = userDetailsService.loadAccountByUsername(username);

        List<TokenSession> validSessions =
                tokenSessionRepository.findByAccountAndIsRevokedFalseAndIsExpiredFalse(account);

        List<TokenSession> revokedSessions = validSessions.stream()
                .peek(session -> {
                    session.setIsRevoked(true);
                    session.setIsExpired(true);
                })
                .toList();

        tokenSessionRepository.saveAll(revokedSessions);

        return new ApiResponse<>(
                true,
                "Đăng xuất thành công, token đã bị revoke",
                null,
                HttpStatus.OK
        );
    }
}
