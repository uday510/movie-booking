package com.app.moviebooking.domain.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BookRequest(
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9_-]{1,64}$") String showId,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9_-]{1,64}$") String userId,
        @NotEmpty @Size(max = 10)
        List<@Pattern(regexp = "^[A-Za-z0-9:_-]{1,32}$") String> seatLabels
) {}
