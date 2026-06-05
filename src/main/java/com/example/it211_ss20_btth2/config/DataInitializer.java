package com.example.it211_ss20_btth2.config;

import com.example.it211_ss20_btth2.entity.Account;
import com.example.it211_ss20_btth2.entity.Artwork;
import com.example.it211_ss20_btth2.entity.Role;
import com.example.it211_ss20_btth2.repository.AccountRepository;
import com.example.it211_ss20_btth2.repository.ArtworkRepository;
import com.example.it211_ss20_btth2.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            RoleRepository roleRepository,
            AccountRepository accountRepository,
            ArtworkRepository artworkRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (accountRepository.count() == 0) {

                Role adminRole = roleRepository.save(
                        Role.builder()
                                .roleName("ROLE_ADMIN")
                                .build()
                );

                Role artistRole = roleRepository.save(
                        Role.builder()
                                .roleName("ROLE_ARTIST")
                                .build()
                );

                Account admin = accountRepository.save(
                        Account.builder()
                                .username("admin")
                                .password(
                                        passwordEncoder.encode(
                                                "123456"
                                        )
                                )
                                .isActive(true)
                                .roles(Set.of(adminRole))
                                .build()
                );

                Account artist1 = accountRepository.save(
                        Account.builder()
                                .username("artist1")
                                .password(
                                        passwordEncoder.encode(
                                                "123456"
                                        )
                                )
                                .isActive(true)
                                .roles(Set.of(artistRole))
                                .build()
                );

                Account artist2 = accountRepository.save(
                        Account.builder()
                                .username("artist2")
                                .password(
                                        passwordEncoder.encode(
                                                "123456"
                                        )
                                )
                                .isActive(true)
                                .roles(Set.of(artistRole))
                                .build()
                );

                artworkRepository.save(
                        Artwork.builder()
                                .title("Public Painting 1")
                                .description("Public artwork by artist1")
                                .isPublished(true)
                                .owner(artist1)
                                .build()
                );

                artworkRepository.save(
                        Artwork.builder()
                                .title("Hidden Sketch 1")
                                .description("Private artwork by artist1")
                                .isPublished(false)
                                .owner(artist1)
                                .build()
                );

                artworkRepository.save(
                        Artwork.builder()
                                .title("Public Sculpture 2")
                                .description("Public artwork by artist2")
                                .isPublished(true)
                                .owner(artist2)
                                .build()
                );

                artworkRepository.save(
                        Artwork.builder()
                                .title("Hidden Draft 2")
                                .description("Private artwork by artist2")
                                .isPublished(false)
                                .owner(artist2)
                                .build()
                );
            }
        };
    }
}