package com.school.assetmanager.dto.response;

import java.time.LocalDateTime;

public record LoanResponseDTO(
        Long id,
        Long deviceId,
        String assetTag,
        String deviceModel,
        Long borrowerId,
        String borrowerName,
        LocalDateTime checkoutDate,
        LocalDateTime expectedReturnDate,
        LocalDateTime returnDate,
        String checkoutNotes,
        String returnNotes,
        boolean overdue) {
}
