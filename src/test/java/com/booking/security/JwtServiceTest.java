package com.booking.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class JwtServiceTest {
	@Test
	void rejectsMissingSecret() {
		assertThrows(IllegalStateException.class, () -> new JwtService("", 86_400_000L));
	}

	@Test
	void rejectsShortSecret() {
		assertThrows(IllegalStateException.class, () -> new JwtService("too-short", 86_400_000L));
	}

	@Test
	void acceptsSecretWithAtLeast256Bits() {
		assertDoesNotThrow(() -> new JwtService("a-secure-test-secret-that-is-at-least-32-bytes", 86_400_000L));
	}
}