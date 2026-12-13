package com.school.assetmanager.service.impl;

import com.school.assetmanager.dto.response.DashboardResponseDTO;
import com.school.assetmanager.enums.DeviceStatus;
import com.school.assetmanager.enums.DeviceType;
import com.school.assetmanager.repository.BorrowerRepository;
import com.school.assetmanager.repository.DeviceRepository;
import com.school.assetmanager.repository.LoanRepository;
import com.school.assetmanager.service.DashboardService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final DeviceRepository deviceRepository;
    private final LoanRepository loanRepository;
    private final BorrowerRepository borrowerRepository;

    public DashboardServiceImpl(
            DeviceRepository deviceRepository,
            LoanRepository loanRepository,
            BorrowerRepository borrowerRepository) {
        this.deviceRepository = deviceRepository;
        this.loanRepository = loanRepository;
        this.borrowerRepository = borrowerRepository;
    }

    @Override
    public DashboardResponseDTO getDashboard() {
        LocalDateTime now = LocalDateTime.now();
        return new DashboardResponseDTO(
                deviceRepository.count(),
                deviceRepository.countByType(DeviceType.NOTEBOOK),
                deviceRepository.countByType(DeviceType.TABLET),
                deviceRepository.countByStatus(DeviceStatus.AVAILABLE),
                deviceRepository.countByStatus(DeviceStatus.IN_USE),
                deviceRepository.countByStatus(DeviceStatus.MAINTENANCE),
                loanRepository.countByReturnDateIsNull(),
                loanRepository.countByReturnDateIsNullAndExpectedReturnDateBefore(now),
                borrowerRepository.countByActiveTrue());
    }
}
