package com.re.ss20b2.controller;

import com.re.ss20b2.dto.ApiResponse;
import com.re.ss20b2.dto.ArtworkDTO;
import com.re.ss20b2.service.ArtworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gallery/artworks")
@RequiredArgsConstructor
public class ArtworkController {

    private final ArtworkService artworkService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ArtworkDTO>>> getArtworks() {
        ApiResponse<List<ArtworkDTO>> response =
                artworkService.getArtworksByRole();

        return new ResponseEntity<>(
                response,
                response.getHttpStatus()
        );
    }
}
