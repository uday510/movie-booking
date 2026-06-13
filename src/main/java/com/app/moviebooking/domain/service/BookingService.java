package com.app.moviebooking.domain.service;

import com.app.moviebooking.common.Ids;
import com.app.moviebooking.Payment;
import com.app.moviebooking.PaymentStatus;
import com.app.moviebooking.domain.*;
import com.app.moviebooking.domain.repository.BookingRepository;
import com.app.moviebooking.domain.repository.PaymentRepository;
import com.app.moviebooking.domain.repository.ShowSeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class BookingService {

    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public BookingService(ShowSeatRepository showSeatRepository,
                          BookingRepository bookingRepository,
                          PaymentRepository paymentRepository) {
        this.showSeatRepository = showSeatRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }


    /**
     * All-or-nothing multi-seat booking in one transaction:
     *      lock all requested seats -> verify all AVAILABLE -> book all ->
     *      record payment -> persist booking.
     *  If any seat is missing or already booked, the whole booking fails
     *  and no seat is left in a changed state(transaction rolls back).
     */
    @Transactional
    public Booking book(String showId, String userId, List<String> seatLabels) {

        // Build seat ids and SORT them - consistent lock-acquisition order
        // across concurrent bookings prevents deadlocks on overlapping seats.
        List<String> showSeatIds = seatLabels.stream()
                .map(label -> showId + ":" + label)
                .sorted()
                .toList();

        // 1.Lock the exact seat rows (SELECT ... FOR UPDATE)
        List<ShowSeat> seats = showSeatRepository.findAllForUpdate(showSeatIds);


        // Guard: every requested seat must actually exist for this must show.
        // A short result means at least one id was bogus -> reject the whole booking.
        if (seats.size() != showSeatIds.size()) {
            throw new IllegalArgumentException("One or more seats does not exist for this show.");
        }

        // 2. Verify ALL seats are free BEFORE changing any (two-pass = atomic intent)
        for (ShowSeat seat : seats) {
            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new IllegalStateException("Seat " + seat.getId() + " is already booked.");
            }
        }

        // 3. Mark all booked and total the (snapshot) prices
        BigDecimal total = BigDecimal.ZERO;
        for (ShowSeat seat : seats) {
            seat.setStatus(SeatStatus.BOOKED);
            total = total.add(seat.getPrice());
        }
        showSeatRepository.saveAll(seats);

        // 1. Mint ids up front so booking <-> payment can cross-reference
        String bookingId = Ids.booking();
        String paymentId = Ids.payment();

        // 5.Record the payment
        Payment payment = new Payment(
                paymentId, bookingId, total,
                PaymentStatus.SUCCESS, PaymentMethod.CARD, Instant.now()
        );
        paymentRepository.save(payment);

        // 6. Persist the booking carrying the payment id
        Booking booking = new Booking(
                bookingId, userId, showId, showSeatIds, total,
                paymentId,
                BookingStatus.CONFIRMED, Instant.now()
        );

        return bookingRepository.save(booking);
    }

    /**
     * Cancel a confirmed booking: free its seats and mark it cancelled.
     * Seats are locked before being flipped so a cancel can't race a
     * concurrent booking on the same seats
     */
    @Transactional
    public void cancel(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("No booking found"));

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Operation not permitted");
        }

        List<ShowSeat> seats = showSeatRepository.findAllForUpdate(booking.getShowSeatIds());
        for (ShowSeat seat : seats) {
            seat.setStatus(SeatStatus.AVAILABLE);
        }

        showSeatRepository.saveAll(seats);

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        paymentRepository.findById(booking.getPaymentId()).ifPresent(p -> {
            p.setStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(p);
        });
    }
}
