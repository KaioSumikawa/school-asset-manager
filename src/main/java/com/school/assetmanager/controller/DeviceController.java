package com.school.assetmanager.controller;

import com.school.assetmanager.dto.request.DeviceRequestDTO;
import com.school.assetmanager.dto.response.DeviceResponseDTO;
import com.school.assetmanager.enums.DeviceStatus;
import com.school.assetmanager.enums.DeviceType;
import com.school.assetmanager.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/devices")
@Validated
@Tag(name = "Dispositivos", description = "Cadastro e consulta de notebooks e tablets.")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    @Operation(summary = "Lista e filtra dispositivos")
    @ApiResponse(responseCode = "200", description = "Lista de dispositivos")
    public List<DeviceResponseDTO> findAll(
            @RequestParam(required = false) DeviceType type,
            @RequestParam(required = false) DeviceStatus status,
            @RequestParam(required = false) String assetTag,
            @RequestParam(required = false) String model) {
        return deviceService.findAll(type, status, assetTag, model);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca dispositivo por ID")
    @ApiResponse(responseCode = "404", description = "Dispositivo não encontrado")
    public DeviceResponseDTO findById(@PathVariable @Positive Long id) {
        return deviceService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Cadastra dispositivo")
    @ApiResponse(responseCode = "201", description = "Dispositivo cadastrado")
    @ApiResponse(responseCode = "409", description = "Patrimônio ou número de série duplicado")
    public ResponseEntity<DeviceResponseDTO> create(@Valid @RequestBody DeviceRequestDTO request) {
        DeviceResponseDTO created = deviceService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza dispositivo")
    @ApiResponse(responseCode = "200", description = "Dispositivo atualizado")
    @ApiResponse(responseCode = "404", description = "Dispositivo não encontrado")
    public DeviceResponseDTO update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody DeviceRequestDTO request) {
        return deviceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui dispositivo sem histórico de empréstimos")
    @ApiResponse(responseCode = "204", description = "Dispositivo excluído")
    @ApiResponse(responseCode = "409", description = "Dispositivo possui histórico de empréstimos")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long id) {
        deviceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
