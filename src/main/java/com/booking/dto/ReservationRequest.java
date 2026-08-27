package com.booking.dto;

import com.booking.enums.ReservationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record ReservationRequest(@NotNull @Positive Long resourceId,
								 ReservationStatus status,
								 @NotNull LocalDateTime startTime,
								 @NotNull LocalDateTime endTime) { }
