package com.school.assetmanager.service.impl;

import com.school.assetmanager.dto.request.DeviceRequestDTO;
import com.school.assetmanager.dto.response.DeviceResponseDTO;
import com.school.assetmanager.enums.DeviceStatus;
import com.school.assetmanager.enums.DeviceType;
import com.school.assetmanager.exception.BusinessRuleException;
import com.school.assetmanager.exception.DuplicateResourceException;
import com.school.assetmanager.exception.ResourceNotFoundException;
import com.school.assetmanager.model.Device;
import com.school.assetmanager.repository.DeviceRepository;
import com.school.assetmanager.repository.LoanRepository;
import com.school.assetmanager.service.DeviceService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    private final LoanRepository loanRepository;

    public DeviceServiceImpl(DeviceRepository deviceRepository, LoanRepository loanRepository) {
        this.deviceRepository = deviceRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    @Transactional
    public DeviceResponseDTO create(DeviceRequestDTO request) {
        String assetTag = request.assetTag().trim();
        String serialNumber = normalizeOptional(request.serialNumber());
        ensureUnique(assetTag, serialNumber, null);

        Device device = new Device();
        applyRequest(device, request);
        device.setAssetTag(assetTag);
        device.setSerialNumber(serialNumber);
        device.setStatus(DeviceStatus.AVAILABLE);
        return toResponse(deviceRepository.save(device));
    }

    @Override
    public List<DeviceResponseDTO> findAll(
            DeviceType type,
            DeviceStatus status,
            String assetTag,
            String model) {
        return deviceRepository.search(
                        type,
                        status,
                        normalizeOptional(assetTag),
                        normalizeOptional(model))
                .stream()
                .map(DeviceServiceImpl::toResponse)
                .toList();
    }

    @Override
    public DeviceResponseDTO findById(Long id) {
        return toResponse(getDevice(id));
    }

    @Override
    @Transactional
    public DeviceResponseDTO update(Long id, DeviceRequestDTO request) {
        Device device = getDeviceForUpdate(id);
        String assetTag = request.assetTag().trim();
        String serialNumber = normalizeOptional(request.serialNumber());
        ensureUnique(assetTag, serialNumber, id);

        DeviceStatus requestedStatus = request.status();
        if (requestedStatus == DeviceStatus.IN_USE && device.getStatus() != DeviceStatus.IN_USE) {
            throw new BusinessRuleException("O status IN_USE é controlado pelas operações de empréstimo.");
        }
        if (device.getStatus() == DeviceStatus.IN_USE
                && requestedStatus != null
                && requestedStatus != DeviceStatus.IN_USE
                && loanRepository.existsByDeviceIdAndReturnDateIsNull(id)) {
            throw new BusinessRuleException("Um dispositivo emprestado não pode ter o status alterado.");
        }

        applyRequest(device, request);
        device.setAssetTag(assetTag);
        device.setSerialNumber(serialNumber);
        return toResponse(deviceRepository.save(device));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Device device = getDeviceForUpdate(id);
        if (loanRepository.existsByDeviceId(id)) {
            throw new BusinessRuleException(
                    "O dispositivo não pode ser excluído porque possui histórico de empréstimos.");
        }
        deviceRepository.delete(device);
    }

    private Device getDevice(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dispositivo não encontrado: " + id));
    }

    private Device getDeviceForUpdate(Long id) {
        return deviceRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dispositivo não encontrado: " + id));
    }

    private void ensureUnique(String assetTag, String serialNumber, Long currentId) {
        boolean duplicateAssetTag = currentId == null
                ? deviceRepository.existsByAssetTag(assetTag)
                : deviceRepository.existsByAssetTagAndIdNot(assetTag, currentId);
        if (duplicateAssetTag) {
            throw new DuplicateResourceException("Já existe um dispositivo com este patrimônio.");
        }

        if (serialNumber != null) {
            boolean duplicateSerial = currentId == null
                    ? deviceRepository.existsBySerialNumber(serialNumber)
                    : deviceRepository.existsBySerialNumberAndIdNot(serialNumber, currentId);
            if (duplicateSerial) {
                throw new DuplicateResourceException("Já existe um dispositivo com este número de série.");
            }
        }
    }

    private void applyRequest(Device device, DeviceRequestDTO request) {
        device.setAssetTag(request.assetTag().trim());
        device.setSerialNumber(normalizeOptional(request.serialNumber()));
        device.setModel(request.model().trim());
        device.setType(request.type());
        device.setNotes(normalizeOptional(request.notes()));
        if (request.status() != null) {
            device.setStatus(request.status());
        }
    }

    private static String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static DeviceResponseDTO toResponse(Device device) {
        return new DeviceResponseDTO(
                device.getId(),
                device.getAssetTag(),
                device.getSerialNumber(),
                device.getModel(),
                device.getType(),
                device.getStatus(),
                device.getNotes(),
                device.getCreatedAt());
    }
}
