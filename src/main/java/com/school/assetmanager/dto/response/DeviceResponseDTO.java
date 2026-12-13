package com.school.assetmanager.dto.response;

import com.school.assetmanager.enums.DeviceStatus;
import com.school.assetmanager.enums.DeviceType;
import java.time.LocalDateTime;

public record DeviceResponseDTO(
        Long id,
        String assetTag,
        String serialNumber,
        String model,
        DeviceType type,
        DeviceStatus status,
        String notes,
        LocalDateTime createdAt) {
}
