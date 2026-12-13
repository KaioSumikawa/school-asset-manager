package com.school.assetmanager.dto.request;

import com.school.assetmanager.enums.DeviceStatus;
import com.school.assetmanager.enums.DeviceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DeviceRequestDTO(
        @NotBlank @Size(max = 100) String assetTag,
        @Size(max = 100) String serialNumber,
        @NotBlank @Size(max = 150) String model,
        @NotNull DeviceType type,
        DeviceStatus status,
        @Size(max = 1000) String notes) {
}
