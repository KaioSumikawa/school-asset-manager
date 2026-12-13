package com.school.assetmanager.dto.response;

public record DashboardResponseDTO(
        long totalDevices,
        long totalNotebooks,
        long totalTablets,
        long availableDevices,
        long borrowedDevices,
        long devicesInMaintenance,
        long openLoans,
        long overdueLoans,
        long activeBorrowers) {
}
