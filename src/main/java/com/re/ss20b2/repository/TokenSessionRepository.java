package com.re.ss20b2.repository;

import com.re.ss20b2.entity.Account;
import com.re.ss20b2.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {

    Optional<TokenSession> findByAccessTokenValue(String accessTokenValue);

    Optional<TokenSession> findByRefreshTokenValue(String refreshTokenValue);

    List<TokenSession> findByAccountAndIsRevokedFalseAndIsExpiredFalse(Account account);
}
