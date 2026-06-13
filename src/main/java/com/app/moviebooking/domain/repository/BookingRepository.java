package com.app.moviebooking.domain.repository;

import com.app.moviebooking.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, String> {
}
