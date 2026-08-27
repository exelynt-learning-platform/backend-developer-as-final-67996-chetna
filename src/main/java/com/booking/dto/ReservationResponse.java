package com.booking.dto;

import com.booking.enums.ReservationStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservationResponse(Long id, Long resourceId, String resourceName, String username,
								  BigDecimal price, ReservationStatus status,
								  LocalDateTime startTime, LocalDateTime endTime) { }
