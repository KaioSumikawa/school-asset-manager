package com.school.assetmanager.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.school.assetmanager.dto.request.DeviceRequestDTO;
import com.school.assetmanager.dto.response.DeviceResponseDTO;
import com.school.assetmanager.enums.DeviceStatus;
import com.school.assetmanager.enums.DeviceType;
import com.school.assetmanager.exception.BusinessRuleException;
import com.school.assetmanager.exception.DuplicateResourceException;
import com.school.assetmanager.model.Device;
import com.school.assetmanager.repository.DeviceRepository;
import com.school.assetmanager.repository.LoanRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeviceServiceImplTest {

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private DeviceServiceImpl deviceService;

    @Test
    void createTrimsFieldsAndStartsDeviceAsAvailable() {
        DeviceRequestDTO request = new DeviceRequestDTO(
                " SCHOOL-001 ",
                " ",
                " Dell Latitude 3420 ",
                DeviceType.NOTEBOOK,
                DeviceStatus.RETIRED,
                null);

        when(deviceRepository.existsByAssetTag("SCHOOL-001")).thenReturn(false);
        when(deviceRepository.save(any(Device.class))).thenAnswer(invocation -> {
            Device device = invocation.getArgument(0);
            device.setId(1L);
            return device;
        });
        DeviceResponseDTO response = deviceService.create(request);

        assertEquals("SCHOOL-001", response.assetTag());
        assertEquals("Dell Latitude 3420", response.model());
        assertEquals(DeviceStatus.AVAILABLE, response.status());
        assertNull(response.serialNumber());
        verify(deviceRepository).save(any(Device.class));
    }

    @Test
    void createRejectsDuplicateAssetTag() {
        when(deviceRepository.existsByAssetTag("SCHOOL-001")).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> deviceService.create(deviceRequest("SCHOOL-001")));

        verify(deviceRepository, never()).save(any(Device.class));
    }

    @Test
    void deleteRejectsDeviceWithLoanHistory() {
        Device device = device(7L, DeviceStatus.AVAILABLE);
        when(deviceRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(device));
        when(loanRepository.existsByDeviceId(7L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> deviceService.delete(7L));

        verify(deviceRepository, never()).delete(any(Device.class));
    }

    private DeviceRequestDTO deviceRequest(String assetTag) {
        return new DeviceRequestDTO(assetTag, null, "Latitude", DeviceType.NOTEBOOK, null, null);
    }

    private Device device(Long id, DeviceStatus status) {
        Device device = new Device();
        device.setId(id);
        device.setAssetTag("SCHOOL-" + id);
        device.setModel("Latitude");
        device.setType(DeviceType.NOTEBOOK);
        device.setStatus(status);
        return device;
    }
}
