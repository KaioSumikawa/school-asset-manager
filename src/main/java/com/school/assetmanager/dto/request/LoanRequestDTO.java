package com.school.assetmanager.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record LoanRequestDTO(
        @NotNull @Positive Long deviceId,
        @NotNull @Positive Long borrowerId,
        LocalDateTime expectedReturnDate,
        @Size(max = 1000) String checkoutNotes) {
}
