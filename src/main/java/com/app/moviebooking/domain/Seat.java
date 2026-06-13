package com.app.moviebooking.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "seat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Seat {

    @Id
    private String id;

    private String screenId;

    private String label;

    private int rowNum;

    private int colNum;

    @Enumerated(EnumType.STRING)
    private SeatCategory category;

}
