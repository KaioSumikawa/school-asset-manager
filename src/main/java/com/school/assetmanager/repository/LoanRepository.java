package com.school.assetmanager.repository;

import com.school.assetmanager.model.Loan;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByReturnDateIsNull();

    List<Loan> findByReturnDateIsNotNull();

    List<Loan> findByDeviceIdOrderByCheckoutDateDesc(Long deviceId);

    List<Loan> findByBorrowerIdOrderByCheckoutDateDesc(Long borrowerId);

    List<Loan> findByReturnDateIsNullAndExpectedReturnDateBefore(LocalDateTime dateTime);

    boolean existsByDeviceId(Long deviceId);

    boolean existsByDeviceIdAndReturnDateIsNull(Long deviceId);

    long countByReturnDateIsNull();

    long countByReturnDateIsNullAndExpectedReturnDateBefore(LocalDateTime dateTime);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Loan l where l.id = :id")
    Optional<Loan> findByIdForUpdate(@Param("id") Long id);
}
