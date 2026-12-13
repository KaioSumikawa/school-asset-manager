package com.school.assetmanager.repository;

import com.school.assetmanager.enums.DeviceStatus;
import com.school.assetmanager.enums.DeviceType;
import com.school.assetmanager.model.Device;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    List<Device> findByStatus(DeviceStatus status);

    List<Device> findByType(DeviceType type);

    boolean existsByAssetTag(String assetTag);

    boolean existsByAssetTagAndIdNot(String assetTag, Long id);

    boolean existsBySerialNumber(String serialNumber);

    boolean existsBySerialNumberAndIdNot(String serialNumber, Long id);

    long countByType(DeviceType type);

    long countByStatus(DeviceStatus status);

    @Query("""
            select d from Device d
            where (:type is null or d.type = :type)
              and (:status is null or d.status = :status)
              and (:assetTag is null or lower(d.assetTag) = lower(:assetTag))
              and (:model is null or lower(d.model) like lower(concat('%', :model, '%')))
            order by d.id
            """)
    List<Device> search(
            @Param("type") DeviceType type,
            @Param("status") DeviceStatus status,
            @Param("assetTag") String assetTag,
            @Param("model") String model);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Device d where d.id = :id")
    Optional<Device> findByIdForUpdate(@Param("id") Long id);
}
