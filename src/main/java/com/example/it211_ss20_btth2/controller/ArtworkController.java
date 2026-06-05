package com.example.it211_ss20_btth2.controller;

import com.example.it211_ss20_btth2.dto.ArtworkDTO;
import com.example.it211_ss20_btth2.service.ArtworkService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gallery/artworks")
public class ArtworkController {

    private final ArtworkService artworkService;

    public ArtworkController(
            ArtworkService artworkService
    ) {
        this.artworkService = artworkService;
    }

    @GetMapping
    public List<ArtworkDTO> getArtworks() {
        return artworkService.getArtworksForCurrentUser();
    }
}