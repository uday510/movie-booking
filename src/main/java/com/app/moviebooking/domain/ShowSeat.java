package com.app.moviebooking.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "show_seat",
        uniqueConstraints = @UniqueConstraint(columnNames = {"showId", "seatId"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShowSeat {

    @Id
    private String id;          // showId + ":" + seatId

    private String showId;
    private String seatId;

    @Enumerated(EnumType.STRING)
    private SeatStatus status = SeatStatus.AVAILABLE;

    @Enumerated(EnumType.STRING)
    private SeatCategory category;

    private BigDecimal price;           // snapshot of the price

    @Version
    private long version;

    public ShowSeat(String showId, Seat seat) {
        this.id = showId + ":" + seat.getId();
        this.showId = showId;
        this.seatId = seat.getId();
        this.category = seat.getCategory();
        this.price = seat.getCategory().getBasePrice();
        this.status = SeatStatus.AVAILABLE;
    }

}
