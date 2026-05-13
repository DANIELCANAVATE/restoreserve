package com.gastrotech.restoreserve.repository;

import com.gastrotech.restoreserve.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUser(AppUser user);

    @Query("""
        SELECT COUNT(r) > 0 FROM Reservation r
        WHERE r.table = :table
        AND r.status = com.gastrotech.restoreserve.entity.Reservation.Status.CONFIRMED
        AND r.reservationDate BETWEEN :from AND :to
        """)
    boolean existsOverlapping(
            @Param("table") RestaurantTable table,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}