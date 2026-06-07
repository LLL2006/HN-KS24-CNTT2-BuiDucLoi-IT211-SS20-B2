package com.re.ss20b2.service;

import com.re.ss20b2.dto.ApiResponse;
import com.re.ss20b2.dto.ArtworkDTO;
import com.re.ss20b2.entity.Artwork;
import com.re.ss20b2.repository.ArtworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtworkServiceImpl implements ArtworkService {

    private final ArtworkRepository artworkRepository;

    @Override
    public ApiResponse<List<ArtworkDTO>> getArtworksByRole() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        List<String> authorities = authentication.getAuthorities()
                .stream()
                .map(item -> item.getAuthority())
                .toList();

        boolean isAdmin = authorities.stream()
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        List<ArtworkDTO> result = artworkRepository.findAll()
                .stream()
                .filter(artwork -> canViewArtwork(artwork, username, isAdmin))
                .map(artwork -> new ArtworkDTO(
                        artwork.getId(),
                        artwork.getTitle(),
                        artwork.getDescription(),
                        artwork.getIsPublished(),
                        artwork.getOwner().getUsername()
                ))
                .toList();

        return new ApiResponse<>(
                true,
                "Lấy danh sách tác phẩm thành công",
                result,
                HttpStatus.OK
        );
    }

    private boolean canViewArtwork(Artwork artwork, String username, boolean isAdmin) {

        if (isAdmin) {
            return true;
        }

        boolean isPublished = Boolean.TRUE.equals(artwork.getIsPublished());

        boolean isOwner = artwork.getOwner()
                .getUsername()
                .equals(username);

        return isPublished || isOwner;
    }
}
