package com.school.assetmanager.controller;

import com.school.assetmanager.dto.request.BorrowerRequestDTO;
import com.school.assetmanager.dto.response.BorrowerResponseDTO;
import com.school.assetmanager.service.BorrowerService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/borrowers")
@Validated
@Tag(name = "Responsáveis", description = "Cadastro, pesquisa e desativação de responsáveis.")
public class BorrowerController {

    private final BorrowerService borrowerService;

    public BorrowerController(BorrowerService borrowerService) {
        this.borrowerService = borrowerService;
    }

    @GetMapping
    @Operation(summary = "Lista e pesquisa responsáveis")
    public List<BorrowerResponseDTO> findAll(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String name) {
        return borrowerService.findAll(active, name);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca responsável por ID")
    @ApiResponse(responseCode = "404", description = "Responsável não encontrado")
    public BorrowerResponseDTO findById(@PathVariable @Positive Long id) {
        return borrowerService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Cadastra responsável")
    @ApiResponse(responseCode = "201", description = "Responsável cadastrado")
    public ResponseEntity<BorrowerResponseDTO> create(@Valid @RequestBody BorrowerRequestDTO request) {
        BorrowerResponseDTO created = borrowerService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza cadastro do responsável")
    @ApiResponse(responseCode = "404", description = "Responsável não encontrado")
    public BorrowerResponseDTO update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BorrowerRequestDTO request) {
        return borrowerService.update(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Desativa responsável sem remover seu histórico")
    @ApiResponse(responseCode = "404", description = "Responsável não encontrado")
    public BorrowerResponseDTO deactivate(@PathVariable @Positive Long id) {
        return borrowerService.deactivate(id);
    }
}
