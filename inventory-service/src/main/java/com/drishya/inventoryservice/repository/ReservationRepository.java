package com.drishya.inventoryservice.repository;

import com.drishya.inventoryservice.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, String> {
}
