package com.gastrotech.restoreserve.service;

import com.gastrotech.restoreserve.dto.*;
import com.gastrotech.restoreserve.entity.*;
import com.gastrotech.restoreserve.entity.AppUser.Role;
import com.gastrotech.restoreserve.exception.ResourceNotFoundException;
import com.gastrotech.restoreserve.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final UserRepository userRepository;

    public ReservationResponseDTO createReservation(ReservationRequestDTO dto, String username) {
        if (dto.reservationDate().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha de la reserva no puede estar en el pasado");
        }

        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        RestaurantTable table = tableRepository.findById(dto.tableId())
                .orElseThrow(() -> new ResourceNotFoundException("Mesa no encontrada con id: " + dto.tableId()));

        LocalDateTime from = dto.reservationDate().minusHours(2);
        LocalDateTime to   = dto.reservationDate().plusHours(2);

        if (reservationRepository.existsOverlapping(table, from, to)) {
            throw new IllegalStateException("La mesa ya tiene una reserva en esa franja horaria");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setTable(table);
        reservation.setReservationDate(dto.reservationDate());
        reservation.setNumberOfGuests(dto.numberOfGuests());

        Reservation saved = reservationRepository.save(reservation);
        return toDTO(saved);
    }

    public List<ReservationResponseDTO> findReservations(String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        // Los admins ven todas; los usuarios solo las suyas
        List<Reservation> reservations = user.getRole() == Role.ROLE_ADMIN
                ? reservationRepository.findAll()
                : reservationRepository.findByUser(user);

        return reservations.stream().map(this::toDTO).toList();
    }

    public void cancelReservation(Long id, String username) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva no encontrada con id: " + id));

        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (user.getRole() != Role.ROLE_ADMIN && !reservation.getUser().getId().equals(user.getId())) {
            throw new IllegalStateException("No tienes permiso para cancelar esta reserva");
        }

        reservation.setStatus(Reservation.Status.CANCELLED);
        reservationRepository.save(reservation);
    }

    private ReservationResponseDTO toDTO(Reservation r) {
        return new ReservationResponseDTO(
                r.getId(),
                r.getTable().getName(),
                r.getUser().getUsername(),
                r.getReservationDate(),
                r.getNumberOfGuests(),
                r.getStatus()
        );
    }
}