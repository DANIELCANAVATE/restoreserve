package com.gastrotech.restoreserve.controller;

import com.gastrotech.restoreserve.dto.*;
import com.gastrotech.restoreserve.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservas")
@SecurityRequirement(name = "bearerAuth")
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping
    @Operation(summary = "Ver reservas (las mías si soy USER, todas si soy ADMIN)")
    public ResponseEntity<List<ReservationResponseDTO>> getReservations() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(reservationService.findReservations(username));
    }

    @PostMapping
    @Operation(summary = "Crear una reserva")
    public ResponseEntity<ReservationResponseDTO> createReservation(
            @Valid @RequestBody ReservationRequestDTO dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(dto, username));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar reserva (soft delete)")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        reservationService.cancelReservation(id, username);
        return ResponseEntity.noContent().build();
    }
}