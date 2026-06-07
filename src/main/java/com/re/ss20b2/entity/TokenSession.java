package com.re.ss20b2.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "token_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 1000)
    private String accessTokenValue;

    @Column(length = 1000)
    private String refreshTokenValue;

    private Boolean isRevoked;

    private Boolean isExpired;

    private Instant refreshExpiryDate;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;
}
