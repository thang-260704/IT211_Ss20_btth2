package com.example.it211_ss20_btth2.repository;

import com.example.it211_ss20_btth2.entity.Artwork;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtworkRepository extends JpaRepository<Artwork, Long> {
}