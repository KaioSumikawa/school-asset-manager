package com.school.assetmanager.controller;

import com.school.assetmanager.dto.request.LoanRequestDTO;
import com.school.assetmanager.dto.request.LoanReturnRequestDTO;
import com.school.assetmanager.dto.response.LoanResponseDTO;
import com.school.assetmanager.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/loans")
@Validated
@Tag(name = "Empréstimos", description = "Retirada, devolução e histórico de movimentações.")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    @Operation(summary = "Lista empréstimos")
    public List<LoanResponseDTO> findAll() {
        return loanService.findAll();
    }

    @GetMapping("/open")
    @Operation(summary = "Lista empréstimos em aberto")
    public List<LoanResponseDTO> findOpen() {
        return loanService.findOpen();
    }

    @GetMapping("/returned")
    @Operation(summary = "Lista empréstimos devolvidos")
    public List<LoanResponseDTO> findReturned() {
        return loanService.findReturned();
    }

    @GetMapping("/overdue")
    @Operation(summary = "Lista empréstimos atrasados")
    public List<LoanResponseDTO> findOverdue() {
        return loanService.findOverdue();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca empréstimo por ID")
    @ApiResponse(responseCode = "404", description = "Empréstimo não encontrado")
    public LoanResponseDTO findById(@PathVariable @Positive Long id) {
        return loanService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Registra retirada de dispositivo")
    @ApiResponse(responseCode = "201", description = "Empréstimo registrado")
    @ApiResponse(responseCode = "409", description = "Dispositivo ou responsável não está apto")
    public ResponseEntity<LoanResponseDTO> create(@Valid @RequestBody LoanRequestDTO request) {
        LoanResponseDTO created = loanService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{id}/return")
    @Operation(summary = "Registra devolução do dispositivo")
    @ApiResponse(responseCode = "200", description = "Devolução registrada")
    @ApiResponse(responseCode = "409", description = "Empréstimo já devolvido")
    public LoanResponseDTO returnLoan(
            @PathVariable @Positive Long id,
            @Valid @RequestBody(required = false) LoanReturnRequestDTO request) {
        return loanService.returnLoan(id, request);
    }

    @GetMapping("/device/{deviceId}/history")
    @Operation(summary = "Consulta histórico de empréstimos do dispositivo")
    @ApiResponse(responseCode = "404", description = "Dispositivo não encontrado")
    public List<LoanResponseDTO> findDeviceHistory(@PathVariable @Positive Long deviceId) {
        return loanService.findDeviceHistory(deviceId);
    }

    @GetMapping("/borrower/{borrowerId}")
    @Operation(summary = "Consulta empréstimos do responsável")
    @ApiResponse(responseCode = "404", description = "Responsável não encontrado")
    public List<LoanResponseDTO> findByBorrower(@PathVariable @Positive Long borrowerId) {
        return loanService.findByBorrower(borrowerId);
    }
}
