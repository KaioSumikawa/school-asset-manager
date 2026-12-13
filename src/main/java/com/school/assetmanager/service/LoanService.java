package com.school.assetmanager.service;

import com.school.assetmanager.dto.request.LoanRequestDTO;
import com.school.assetmanager.dto.request.LoanReturnRequestDTO;
import com.school.assetmanager.dto.response.LoanResponseDTO;
import java.util.List;

public interface LoanService {

    LoanResponseDTO create(LoanRequestDTO request);

    LoanResponseDTO returnLoan(Long id, LoanReturnRequestDTO request);

    List<LoanResponseDTO> findAll();

    LoanResponseDTO findById(Long id);

    List<LoanResponseDTO> findOpen();

    List<LoanResponseDTO> findReturned();

    List<LoanResponseDTO> findOverdue();

    List<LoanResponseDTO> findDeviceHistory(Long deviceId);

    List<LoanResponseDTO> findByBorrower(Long borrowerId);
}
