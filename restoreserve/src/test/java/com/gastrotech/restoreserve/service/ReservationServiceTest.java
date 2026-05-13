package com.gastrotech.restoreserve.service;

import com.gastrotech.restoreserve.dto.ReservationRequestDTO;
import com.gastrotech.restoreserve.entity.*;
import com.gastrotech.restoreserve.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private TableRepository tableRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private ReservationService reservationService;

    @Test
    @DisplayName("No se puede crear una reserva en el pasado")
    void shouldRejectPastReservation() {
        AppUser mockUser = new AppUser();
        mockUser.setUsername("testuser");

        RestaurantTable mockTable = new RestaurantTable();
        mockTable.setId(1L);
        mockTable.setName("Mesa 1");

        LocalDateTime pastDate = LocalDateTime.now().minusDays(1);
        ReservationRequestDTO dto = new ReservationRequestDTO(1L, pastDate, 2);

        assertThrows(IllegalArgumentException.class,
                () -> reservationService.createReservation(dto, "testuser"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("No se puede reservar una mesa con solapamiento de 2 horas")
    void shouldRejectOverlappingReservation() {
        AppUser mockUser = new AppUser();
        mockUser.setUsername("testuser");

        RestaurantTable mockTable = new RestaurantTable();
        mockTable.setId(1L);

        LocalDateTime futureDate = LocalDateTime.now().plusDays(1);
        ReservationRequestDTO dto = new ReservationRequestDTO(1L, futureDate, 2);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUser));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(mockTable));
        when(reservationRepository.existsOverlapping(any(), any(), any())).thenReturn(true);

        assertThrows(IllegalStateException.class,
                () -> reservationService.createReservation(dto, "testuser"));
        verify(reservationRepository, never()).save(any());
    }
}