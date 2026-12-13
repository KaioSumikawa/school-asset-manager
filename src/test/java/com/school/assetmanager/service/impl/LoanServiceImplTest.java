package com.school.assetmanager.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.school.assetmanager.dto.request.LoanRequestDTO;
import com.school.assetmanager.dto.request.LoanReturnRequestDTO;
import com.school.assetmanager.dto.response.LoanResponseDTO;
import com.school.assetmanager.enums.DeviceStatus;
import com.school.assetmanager.enums.DeviceType;
import com.school.assetmanager.exception.BusinessRuleException;
import com.school.assetmanager.model.Borrower;
import com.school.assetmanager.model.Device;
import com.school.assetmanager.model.Loan;
import com.school.assetmanager.repository.BorrowerRepository;
import com.school.assetmanager.repository.DeviceRepository;
import com.school.assetmanager.repository.LoanRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private BorrowerRepository borrowerRepository;

    @InjectMocks
    private LoanServiceImpl loanService;

    @Test
    void createRejectsDeviceThatIsNotAvailable() {
        Device device = device(DeviceStatus.MAINTENANCE);
        when(deviceRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(device));
        when(borrowerRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(borrower(true)));

        assertThrows(
                BusinessRuleException.class,
                () -> loanService.create(new LoanRequestDTO(1L, 2L, null, null)));

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void createRejectsInactiveBorrower() {
        when(deviceRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(device(DeviceStatus.AVAILABLE)));
        when(borrowerRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(borrower(false)));

        assertThrows(
                BusinessRuleException.class,
                () -> loanService.create(new LoanRequestDTO(1L, 2L, null, null)));

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void createRegistersLoanAndMarksDeviceInUse() {
        Device device = device(DeviceStatus.AVAILABLE);
        Borrower borrower = borrower(true);
        when(deviceRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(device));
        when(borrowerRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(borrower));
        when(loanRepository.existsByDeviceIdAndReturnDateIsNull(1L)).thenReturn(false);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            loan.setId(10L);
            return loan;
        });

        LoanResponseDTO response = loanService.create(new LoanRequestDTO(
                1L, 2L, LocalDateTime.now().plusDays(3), "Carregador incluído"));

        assertEquals(10L, response.id());
        assertEquals(1L, response.deviceId());
        assertEquals(2L, response.borrowerId());
        assertNotNull(response.checkoutDate());
        assertEquals(DeviceStatus.IN_USE, device.getStatus());
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void returnLoanSetsReturnDateAndMakesDeviceAvailable() {
        Loan loan = loan(null, device(DeviceStatus.IN_USE), borrower(true));
        when(loanRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoanResponseDTO response = loanService.returnLoan(10L, new LoanReturnRequestDTO("Sem avarias"));

        assertNotNull(response.returnDate());
        assertEquals("Sem avarias", response.returnNotes());
        assertEquals(DeviceStatus.AVAILABLE, loan.getDevice().getStatus());
        verify(loanRepository).save(loan);
    }

    @Test
    void returnLoanRejectsAlreadyReturnedLoan() {
        Loan loan = loan(LocalDateTime.now().minusHours(1), device(DeviceStatus.AVAILABLE), borrower(true));
        when(loanRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(loan));

        assertThrows(
                BusinessRuleException.class,
                () -> loanService.returnLoan(10L, new LoanReturnRequestDTO(null)));

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void findOverdueMarksOpenLoanWithPastExpectedReturnAsOverdue() {
        Loan overdueLoan = loan(null, device(DeviceStatus.IN_USE), borrower(true));
        overdueLoan.setExpectedReturnDate(LocalDateTime.now().minusMinutes(1));
        when(loanRepository.findByReturnDateIsNullAndExpectedReturnDateBefore(any(LocalDateTime.class)))
                .thenReturn(List.of(overdueLoan));

        List<LoanResponseDTO> overdueLoans = loanService.findOverdue();

        assertEquals(1, overdueLoans.size());
        assertTrue(overdueLoans.get(0).overdue());
    }

    private Device device(DeviceStatus status) {
        Device device = new Device();
        device.setId(1L);
        device.setAssetTag("SCHOOL-001");
        device.setModel("Latitude");
        device.setType(DeviceType.NOTEBOOK);
        device.setStatus(status);
        return device;
    }

    private Borrower borrower(boolean active) {
        Borrower borrower = new Borrower();
        borrower.setId(2L);
        borrower.setName("Pessoa de Teste");
        borrower.setRoleOrDepartment("Setor de teste");
        borrower.setActive(active);
        return borrower;
    }

    private Loan loan(LocalDateTime returnDate, Device device, Borrower borrower) {
        Loan loan = new Loan();
        loan.setId(10L);
        loan.setDevice(device);
        loan.setBorrower(borrower);
        loan.setCheckoutDate(LocalDateTime.now().minusDays(1));
        loan.setReturnDate(returnDate);
        return loan;
    }
}
