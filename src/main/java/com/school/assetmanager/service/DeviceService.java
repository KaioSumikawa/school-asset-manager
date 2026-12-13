package com.school.assetmanager.service;

import com.school.assetmanager.dto.request.DeviceRequestDTO;
import com.school.assetmanager.dto.response.DeviceResponseDTO;
import com.school.assetmanager.enums.DeviceStatus;
import com.school.assetmanager.enums.DeviceType;
import java.util.List;

public interface DeviceService {

    DeviceResponseDTO create(DeviceRequestDTO request);

    List<DeviceResponseDTO> findAll(
            DeviceType type,
            DeviceStatus status,
            String assetTag,
            String model);

    DeviceResponseDTO findById(Long id);

    DeviceResponseDTO update(Long id, DeviceRequestDTO request);

    void delete(Long id);
}
