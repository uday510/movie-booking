package com.app.moviebooking.domain.repository;

import com.app.moviebooking.domain.ShowSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShowSeatRepository extends JpaRepository<ShowSeat, String> {

    /**
     *
     * SELECT ... FOR UPDATE - locks these exact seat rows for the duration
     * of the surrounding transaction. A second transaction asking for the
     * same rows blocks until this one commits, then sees the updated status.
     * This is the core no-double-booking guarantee.
     *
     *
     * Txn A: SELECT seat B1 FOR UPDATE   → acquires row lock, sees AVAILABLE
     * Txn B: SELECT seat B1 FOR UPDATE   → BLOCKS (A holds the lock)
     * Txn A: set B1 = BOOKED, commit     → lock released
     * Txn B: unblocks, now sees B1 = BOOKED → throws "already booked"
     *
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ShowSeat s where s.id in :ids")
    List<ShowSeat> findAllForUpdate(@Param("ids") List<String> ids);


    List<ShowSeat> findByShowId(String showId);

}
