package com.app.moviebooking.seed;

import com.app.moviebooking.domain.Seat;
import com.app.moviebooking.domain.SeatCategory;
import com.app.moviebooking.domain.ShowSeat;
import com.app.moviebooking.domain.repository.ShowSeatRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnProperty(name = "booking.seed-on-startup", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private final ShowSeatRepository showSeatRepo;

    public DataSeeder(ShowSeatRepository showSeatRepo) {
        this.showSeatRepo = showSeatRepo;
    }

    @Override
    public void run(String... args) {
        String showId = "s1";

        // idempotent — don't re-seed on every restart
        if (!showSeatRepo.findByShowId(showId).isEmpty()) {
            System.out.println(">>> Show " + showId + " already seeded, skipping");
            return;
        }

        // 3 rows (A,B,C) x 5 = 15 GOLD seats
        List<ShowSeat> seats = new ArrayList<>();
        for (int row = 0; row < 3; row++) {
            for (int col = 1; col <= 5; col++) {
                String label = (char) ('A' + row) + String.valueOf(col);   // A1..C5

                // Seat id IS the label, so ShowSeat id = showId + ":" + label
                // matches exactly how BookingService builds the lookup id.
                Seat seat = new Seat(label, "scr1", label, row, col, SeatCategory.GOLD);

                ShowSeat showSeat = new ShowSeat(showId, seat);   // id -> "s1:A1"
                seats.add(showSeat);
            }
        }
        showSeatRepo.saveAll(seats);

        System.out.println(">>> Seeded show " + showId + " with " + seats.size() + " seats (A1..C5)");
    }
}