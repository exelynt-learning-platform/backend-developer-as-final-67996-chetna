package com.booking.dto;

import java.math.BigDecimal;

public record ResourceResponse(Long id, String name, String description, BigDecimal price, boolean available) { }