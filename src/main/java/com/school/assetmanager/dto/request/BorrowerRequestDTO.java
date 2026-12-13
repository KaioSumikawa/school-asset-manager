package com.school.assetmanager.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BorrowerRequestDTO(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 150) String roleOrDepartment,
        @Email @Size(max = 254) String email) {
}
