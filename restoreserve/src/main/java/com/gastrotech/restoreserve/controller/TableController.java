package com.gastrotech.restoreserve.controller;

import com.gastrotech.restoreserve.dto.*;
import com.gastrotech.restoreserve.service.TableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tables")
@RequiredArgsConstructor
@Tag(name = "Mesas")
@SecurityRequirement(name = "bearerAuth")
public class TableController {

    private final TableService tableService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar todas las mesas (solo ADMIN)")
    public ResponseEntity<List<TableResponseDTO>> getAllTables() {
        return ResponseEntity.ok(tableService.findAllTables());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear nueva mesa (solo ADMIN)")
    public ResponseEntity<TableResponseDTO> createTable(@Valid @RequestBody TableRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tableService.createTable(dto));
    }
}