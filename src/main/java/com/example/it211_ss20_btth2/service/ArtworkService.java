package com.example.it211_ss20_btth2.service;

import com.example.it211_ss20_btth2.dto.ArtworkDTO;
import com.example.it211_ss20_btth2.entity.Account;
import com.example.it211_ss20_btth2.entity.Artwork;
import com.example.it211_ss20_btth2.repository.AccountRepository;
import com.example.it211_ss20_btth2.repository.ArtworkRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArtworkService {

    private final ArtworkRepository artworkRepository;

    private final AccountRepository accountRepository;

    public ArtworkService(
            ArtworkRepository artworkRepository,
            AccountRepository accountRepository
    ) {
        this.artworkRepository = artworkRepository;
        this.accountRepository = accountRepository;
    }

    public List<ArtworkDTO> getArtworksForCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        String username = authentication.getName();

        Account currentAccount =
                accountRepository.findByUsername(username)
                        .orElseThrow();

        List<String> authorities =
                authentication.getAuthorities()
                        .stream()
                        .map(authority ->
                                authority.getAuthority()
                        )
                        .toList();

        boolean isAdmin =
                authorities.stream()
                        .anyMatch(role ->
                                role.equals("ROLE_ADMIN")
                        );

        boolean isArtist =
                authorities.stream()
                        .anyMatch(role ->
                                role.equals("ROLE_ARTIST")
                        );

        return artworkRepository.findAll()
                .stream()
                .filter(artwork -> {
                    if (isAdmin) {
                        return true;
                    }

                    if (isArtist) {
                        return artwork.isPublished()
                                || artwork.getOwner()
                                .getId()
                                .equals(currentAccount.getId());
                    }

                    return artwork.isPublished();
                })
                .map(this::toDTO)
                .toList();
    }

    private ArtworkDTO toDTO(
            Artwork artwork
    ) {
        return new ArtworkDTO(
                artwork.getId(),
                artwork.getTitle(),
                artwork.getDescription(),
                artwork.isPublished(),
                artwork.getOwner().getUsername()
        );
    }
}