package com.example.it211_ss20_btth2.service;

import com.example.it211_ss20_btth2.dto.*;
import com.example.it211_ss20_btth2.entity.Account;
import com.example.it211_ss20_btth2.entity.TokenSession;
import com.example.it211_ss20_btth2.jwt.JwtService;
import com.example.it211_ss20_btth2.repository.AccountRepository;
import com.example.it211_ss20_btth2.repository.TokenSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final AccountRepository accountRepository;

    private final TokenSessionRepository tokenSessionRepository;

    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            AccountRepository accountRepository,
            TokenSessionRepository tokenSessionRepository,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.accountRepository = accountRepository;
        this.tokenSessionRepository = tokenSessionRepository;
        this.jwtService = jwtService;
    }

    public AuthResponse login(
            AuthRequest request
    ) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Account account =
                accountRepository.findByUsername(
                        request.getUsername()
                ).orElseThrow();

        String accessToken =
                jwtService.generateAccessToken(account);

        String refreshToken =
                jwtService.generateRefreshToken(account);

        saveRefreshToken(account, refreshToken);

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer"
        );
    }

    public AuthResponse refresh(
            RefreshRequest request
    ) {
        TokenSession tokenSession =
                tokenSessionRepository.findByRefreshTokenValue(
                        request.getRefreshToken()
                ).orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Refresh Token không tồn tại"
                        )
                );

        if (tokenSession.isRevoked()
                || tokenSession.isExpired()
                || !jwtService.isTokenValid(
                request.getRefreshToken()
        )
        ) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh Token không hợp lệ"
            );
        }

        Account account =
                tokenSession.getAccount();

        String newAccessToken =
                jwtService.generateAccessToken(account);

        return new AuthResponse(
                newAccessToken,
                request.getRefreshToken(),
                "Bearer"
        );
    }

    @Transactional
    public String logout(
            String username
    ) {
        Account account =
                accountRepository.findByUsername(username)
                        .orElseThrow();

        tokenSessionRepository
                .findAllByAccountAndIsExpiredFalseAndIsRevokedFalse(
                        account
                )
                .stream()
                .peek(token -> token.setRevoked(true))
                .peek(token -> token.setExpired(true))
                .forEach(tokenSessionRepository::save);

        SecurityContextHolder.clearContext();

        return "Logout thành công. Refresh Token đã bị revoke.";
    }

    private void saveRefreshToken(
            Account account,
            String refreshToken
    ) {
        TokenSession tokenSession = TokenSession.builder()
                .account(account)
                .refreshTokenValue(refreshToken)
                .isExpired(false)
                .isRevoked(false)
                .build();

        tokenSessionRepository.save(tokenSession);
    }
}