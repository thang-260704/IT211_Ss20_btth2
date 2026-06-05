package com.example.it211_ss20_btth2.service;

import com.example.it211_ss20_btth2.entity.Account;
import com.example.it211_ss20_btth2.repository.AccountRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final AccountRepository accountRepository;

    public CustomUserDetailsService(
            AccountRepository accountRepository
    ) {
        this.accountRepository = accountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(
            String username
    ) throws UsernameNotFoundException {

        Account account =
                accountRepository.findByUsername(username)
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "Không tìm thấy account: " + username
                                )
                        );

        return new User(
                account.getUsername(),
                account.getPassword(),
                account.isActive(),
                true,
                true,
                true,
                account.getRoles()
                        .stream()
                        .map(role ->
                                new SimpleGrantedAuthority(
                                        role.getRoleName()
                                )
                        )
                        .toList()
        );
    }
}