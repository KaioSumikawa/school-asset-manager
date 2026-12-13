package com.school.assetmanager.dto.request;

import jakarta.validation.constraints.Size;

public record LoanReturnRequestDTO(
        @Size(max = 1000) String returnNotes) {
}
