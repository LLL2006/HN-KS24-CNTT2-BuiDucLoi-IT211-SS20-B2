package com.re.ss20b2.config;

import com.re.ss20b2.entity.*;
import com.re.ss20b2.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    private final AccountRepository accountRepository;

    private final ArtworkRepository artworkRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (accountRepository.count() > 0) {
            return;
        }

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
                        .password(passwordEncoder.encode("123456"))
                        .isActive(true)
                        .roles(Set.of(adminRole))
                        .build()
        );

        Account artist1 = accountRepository.save(
                Account.builder()
                        .username("artist1")
                        .password(passwordEncoder.encode("123456"))
                        .isActive(true)
                        .roles(Set.of(artistRole))
                        .build()
        );

        Account artist2 = accountRepository.save(
                Account.builder()
                        .username("artist2")
                        .password(passwordEncoder.encode("123456"))
                        .isActive(true)
                        .roles(Set.of(artistRole))
                        .build()
        );

        artworkRepository.save(
                Artwork.builder()
                        .title("Public Artwork 1")
                        .description("Tác phẩm công khai của artist1")
                        .isPublished(true)
                        .owner(artist1)
                        .build()
        );

        artworkRepository.save(
                Artwork.builder()
                        .title("Hidden Artwork Artist1")
                        .description("Tác phẩm ẩn của artist1")
                        .isPublished(false)
                        .owner(artist1)
                        .build()
        );

        artworkRepository.save(
                Artwork.builder()
                        .title("Public Artwork 2")
                        .description("Tác phẩm công khai của artist2")
                        .isPublished(true)
                        .owner(artist2)
                        .build()
        );

        artworkRepository.save(
                Artwork.builder()
                        .title("Hidden Artwork Artist2")
                        .description("Tác phẩm ẩn của artist2")
                        .isPublished(false)
                        .owner(artist2)
                        .build()
        );
    }
}
