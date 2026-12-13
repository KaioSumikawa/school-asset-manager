package com.school.assetmanager.service.impl;

import com.school.assetmanager.dto.request.LoanRequestDTO;
import com.school.assetmanager.dto.request.LoanReturnRequestDTO;
import com.school.assetmanager.dto.response.LoanResponseDTO;
import com.school.assetmanager.enums.DeviceStatus;
import com.school.assetmanager.exception.BusinessRuleException;
import com.school.assetmanager.exception.ResourceNotFoundException;
import com.school.assetmanager.model.Borrower;
import com.school.assetmanager.model.Device;
import com.school.assetmanager.model.Loan;
import com.school.assetmanager.repository.BorrowerRepository;
import com.school.assetmanager.repository.DeviceRepository;
import com.school.assetmanager.repository.LoanRepository;
import com.school.assetmanager.service.LoanService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final DeviceRepository deviceRepository;
    private final BorrowerRepository borrowerRepository;

    public LoanServiceImpl(
            LoanRepository loanRepository,
            DeviceRepository deviceRepository,
            BorrowerRepository borrowerRepository) {
        this.loanRepository = loanRepository;
        this.deviceRepository = deviceRepository;
        this.borrowerRepository = borrowerRepository;
    }

    @Override
    @Transactional
    public LoanResponseDTO create(LoanRequestDTO request) {
        Device device = deviceRepository.findByIdForUpdate(request.deviceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dispositivo não encontrado: " + request.deviceId()));
        Borrower borrower = borrowerRepository.findByIdForUpdate(request.borrowerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Responsável não encontrado: " + request.borrowerId()));

        if (device.getStatus() != DeviceStatus.AVAILABLE
                || loanRepository.existsByDeviceIdAndReturnDateIsNull(device.getId())) {
            throw new BusinessRuleException("O dispositivo não está disponível para empréstimo.");
        }
        if (!Boolean.TRUE.equals(borrower.getActive())) {
            throw new BusinessRuleException("Responsáveis inativos não podem realizar empréstimos.");
        }

        LocalDateTime checkoutDate = LocalDateTime.now();
        if (request.expectedReturnDate() != null
                && request.expectedReturnDate().isBefore(checkoutDate)) {
            throw new BusinessRuleException(
                    "A data prevista de devolução não pode ser anterior à retirada.");
        }

        Loan loan = new Loan();
        loan.setDevice(device);
        loan.setBorrower(borrower);
        loan.setCheckoutDate(checkoutDate);
        loan.setExpectedReturnDate(request.expectedReturnDate());
        loan.setCheckoutNotes(normalizeOptional(request.checkoutNotes()));
        device.setStatus(DeviceStatus.IN_USE);

        return toResponse(loanRepository.save(loan), checkoutDate);
    }

    @Override
    @Transactional
    public LoanResponseDTO returnLoan(Long id, LoanReturnRequestDTO request) {
        Loan loan = loanRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo não encontrado: " + id));
        if (loan.getReturnDate() != null) {
            throw new BusinessRuleException("Este empréstimo já foi devolvido.");
        }

        LocalDateTime returnDate = LocalDateTime.now();
        loan.setReturnDate(returnDate);
        loan.setReturnNotes(request == null ? null : normalizeOptional(request.returnNotes()));
        loan.getDevice().setStatus(DeviceStatus.AVAILABLE);
        return toResponse(loanRepository.save(loan), returnDate);
    }

    @Override
    public List<LoanResponseDTO> findAll() {
        return map(loanRepository.findAll(), LocalDateTime.now());
    }

    @Override
    public LoanResponseDTO findById(Long id) {
        return toResponse(getLoan(id), LocalDateTime.now());
    }

    @Override
    public List<LoanResponseDTO> findOpen() {
        return map(loanRepository.findByReturnDateIsNull(), LocalDateTime.now());
    }

    @Override
    public List<LoanResponseDTO> findReturned() {
        return map(loanRepository.findByReturnDateIsNotNull(), LocalDateTime.now());
    }

    @Override
    public List<LoanResponseDTO> findOverdue() {
        LocalDateTime now = LocalDateTime.now();
        return map(loanRepository.findByReturnDateIsNullAndExpectedReturnDateBefore(now), now);
    }

    @Override
    public List<LoanResponseDTO> findDeviceHistory(Long deviceId) {
        if (!deviceRepository.existsById(deviceId)) {
            throw new ResourceNotFoundException("Dispositivo não encontrado: " + deviceId);
        }
        return map(loanRepository.findByDeviceIdOrderByCheckoutDateDesc(deviceId), LocalDateTime.now());
    }

    @Override
    public List<LoanResponseDTO> findByBorrower(Long borrowerId) {
        if (!borrowerRepository.existsById(borrowerId)) {
            throw new ResourceNotFoundException("Responsável não encontrado: " + borrowerId);
        }
        return map(loanRepository.findByBorrowerIdOrderByCheckoutDateDesc(borrowerId), LocalDateTime.now());
    }

    private Loan getLoan(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo não encontrado: " + id));
    }

    private List<LoanResponseDTO> map(List<Loan> loans, LocalDateTime now) {
        return loans.stream().map(loan -> toResponse(loan, now)).toList();
    }

    private LoanResponseDTO toResponse(Loan loan, LocalDateTime now) {
        Device device = loan.getDevice();
        Borrower borrower = loan.getBorrower();
        boolean overdue = loan.getReturnDate() == null
                && loan.getExpectedReturnDate() != null
                && loan.getExpectedReturnDate().isBefore(now);
        return new LoanResponseDTO(
                loan.getId(),
                device.getId(),
                device.getAssetTag(),
                device.getModel(),
                borrower.getId(),
                borrower.getName(),
                loan.getCheckoutDate(),
                loan.getExpectedReturnDate(),
                loan.getReturnDate(),
                loan.getCheckoutNotes(),
                loan.getReturnNotes(),
                overdue);
    }

    private static String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
