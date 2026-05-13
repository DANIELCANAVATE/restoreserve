package com.gastrotech.restoreserve.dto;

import com.gastrotech.restoreserve.entity.Reservation.Status;
import java.time.LocalDateTime;

public record ReservationResponseDTO(
        Long id,
        String tableName,
        String customerUsername,
        LocalDateTime reservationDate,
        int numberOfGuests,
        Status status
) {}