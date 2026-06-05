package com.example.it211_ss20_btth2.repository;

import com.example.it211_ss20_btth2.entity.Account;
import com.example.it211_ss20_btth2.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository
        extends JpaRepository<TokenSession, Long> {

    Optional<TokenSession> findByRefreshTokenValue(
            String refreshTokenValue
    );

    List<TokenSession> findAllByAccountAndIsExpiredFalseAndIsRevokedFalse(
            Account account
    );
}