package com.re.ss20b2.service;


import com.re.ss20b2.dto.ApiResponse;
import com.re.ss20b2.dto.ArtworkDTO;

import java.util.List;

public interface ArtworkService {

    ApiResponse<List<ArtworkDTO>> getArtworksByRole();
}
