package com.school.assetmanager.repository;

import com.school.assetmanager.model.Borrower;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BorrowerRepository extends JpaRepository<Borrower, Long> {

    List<Borrower> findByNameContainingIgnoreCase(String name);

    List<Borrower> findByActiveTrue();

    long countByActiveTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Borrower b where b.id = :id")
    Optional<Borrower> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select b from Borrower b
            where (:active is null or b.active = :active)
              and (:name is null or lower(b.name) like lower(concat('%', :name, '%')))
            order by b.name
            """)
    List<Borrower> search(
            @Param("active") Boolean active,
            @Param("name") String name);
}
