package com.re.ss20b2.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ArtworkDTO {

    private Long id;

    private String title;

    private String description;

    private Boolean isPublished;

    private String ownerUsername;
}
