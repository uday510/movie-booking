package com.app.moviebooking.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "booking")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    private String id;

    private String userId;

    private String showId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "booking_seat",
            joinColumns = @JoinColumn(name = "booking_id")
    )
    private List<String> showSeatIds;

    private BigDecimal totalAmount;

    private String paymentId;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private Instant createdAt;
}
