package com.app.moviebooking.domain.web.dto;

import com.app.moviebooking.domain.Booking;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BookingResponse (
        String bookingId,
        String userId,
        String showId,
        List<String> seatIds,
        BigDecimal totalAmount,
        String paymentId,
        String status,
        Instant createdAt
) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(
                sanitizeId(b.getId()),
                sanitizeId(b.getUserId()),
                sanitizeId(b.getShowId()),
                b.getShowSeatIds().stream().map(BookingResponse::sanitizeId).toList(),
                b.getTotalAmount(),
                sanitizeId(b.getPaymentId()),
                b.getStatus().name(),
                b.getCreatedAt()
        );
    }

    private static String sanitizeId(String v) {
        if (v == null) return null;
        if (!v.matches("^[A-Za-z0-9:_-]{1,64}$")) {
            throw new IllegalStateException("Unexpected id format");
        }
        return v;
    }
}
