package com.school.assetmanager.service;

import com.school.assetmanager.dto.request.BorrowerRequestDTO;
import com.school.assetmanager.dto.response.BorrowerResponseDTO;
import java.util.List;

public interface BorrowerService {

    BorrowerResponseDTO create(BorrowerRequestDTO request);

    List<BorrowerResponseDTO> findAll(Boolean active, String name);

    BorrowerResponseDTO findById(Long id);

    BorrowerResponseDTO update(Long id, BorrowerRequestDTO request);

    BorrowerResponseDTO deactivate(Long id);
}
