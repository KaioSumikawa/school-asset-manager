package com.school.assetmanager.dto.response;

public record BorrowerResponseDTO(
        Long id,
        String name,
        String roleOrDepartment,
        String email,
        Boolean active) {
}
