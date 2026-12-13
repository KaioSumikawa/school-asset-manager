package com.school.assetmanager.service.impl;

import com.school.assetmanager.dto.request.BorrowerRequestDTO;
import com.school.assetmanager.dto.response.BorrowerResponseDTO;
import com.school.assetmanager.exception.ResourceNotFoundException;
import com.school.assetmanager.model.Borrower;
import com.school.assetmanager.repository.BorrowerRepository;
import com.school.assetmanager.service.BorrowerService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BorrowerServiceImpl implements BorrowerService {

    private final BorrowerRepository borrowerRepository;

    public BorrowerServiceImpl(BorrowerRepository borrowerRepository) {
        this.borrowerRepository = borrowerRepository;
    }

    @Override
    @Transactional
    public BorrowerResponseDTO create(BorrowerRequestDTO request) {
        Borrower borrower = new Borrower();
        applyRequest(borrower, request);
        borrower.setActive(true);
        return toResponse(borrowerRepository.save(borrower));
    }

    @Override
    public List<BorrowerResponseDTO> findAll(Boolean active, String name) {
        return borrowerRepository.search(active, normalizeOptional(name))
                .stream()
                .map(BorrowerServiceImpl::toResponse)
                .toList();
    }

    @Override
    public BorrowerResponseDTO findById(Long id) {
        return toResponse(getBorrower(id));
    }

    @Override
    @Transactional
    public BorrowerResponseDTO update(Long id, BorrowerRequestDTO request) {
        Borrower borrower = getBorrowerForUpdate(id);
        applyRequest(borrower, request);
        return toResponse(borrowerRepository.save(borrower));
    }

    @Override
    @Transactional
    public BorrowerResponseDTO deactivate(Long id) {
        Borrower borrower = getBorrowerForUpdate(id);
        borrower.setActive(false);
        return toResponse(borrowerRepository.save(borrower));
    }

    private Borrower getBorrower(Long id) {
        return borrowerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Responsável não encontrado: " + id));
    }

    private Borrower getBorrowerForUpdate(Long id) {
        return borrowerRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Responsável não encontrado: " + id));
    }

    private void applyRequest(Borrower borrower, BorrowerRequestDTO request) {
        borrower.setName(request.name().trim());
        borrower.setRoleOrDepartment(request.roleOrDepartment().trim());
        borrower.setEmail(normalizeOptional(request.email()));
    }

    private static String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static BorrowerResponseDTO toResponse(Borrower borrower) {
        return new BorrowerResponseDTO(
                borrower.getId(),
                borrower.getName(),
                borrower.getRoleOrDepartment(),
                borrower.getEmail(),
                borrower.getActive());
    }
}
