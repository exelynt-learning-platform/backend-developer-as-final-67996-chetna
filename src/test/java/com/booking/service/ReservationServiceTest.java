package com.booking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import com.booking.dto.ReservationRequest;
import com.booking.entity.Resource;
import com.booking.entity.User;
import com.booking.enums.ReservationStatus;
import com.booking.repository.ReservationRepository;
import com.booking.repository.ResourceRepository;
import com.booking.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
	@Mock private ReservationRepository reservations;
	@Mock private ResourceRepository resources;
	@Mock private UserRepository users;

	private ReservationService service;
	private User user;
	private Resource resource;

	@BeforeEach
	void setUp() {
		service = new ReservationService(reservations, resources, users);
		user = new User();
		user.setUsername("user");
		resource = new Resource();
		resource.setName("Room");
		resource.setPrice(new BigDecimal("25.00"));
	}

	@Test
	void nonAdminCannotChooseReservationStatus() {
		when(users.findByUsername("user")).thenReturn(Optional.of(user));
		when(resources.findById(1L)).thenReturn(Optional.of(resource));
		when(reservations.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		ReservationRequest request = request(ReservationStatus.CONFIRMED);

		var response = service.create("user", false, request);

		assertEquals(ReservationStatus.PENDING, response.status());
	}

	@Test
	void rejectsEndTimeBeforeStartTime() {
		when(users.findByUsername("user")).thenReturn(Optional.of(user));
		when(resources.findById(1L)).thenReturn(Optional.of(resource));
		ReservationRequest request = new ReservationRequest(1L, null,
				LocalDateTime.of(2026, 1, 2, 12, 0), LocalDateTime.of(2026, 1, 2, 11, 0));

		assertThrows(IllegalArgumentException.class, () -> service.create("user", false, request));
		verify(reservations, never()).save(any());
	}

	@Test
	void rejectsPriceRangeWithMinimumAboveMaximum() {
		assertThrows(IllegalArgumentException.class,
				() -> service.find("user", false, null, new BigDecimal("20"), new BigDecimal("10"), 0, 10, null));
		verify(reservations, never()).findAll(any(org.springframework.data.jpa.domain.Specification.class), any(Pageable.class));
	}

	@Test
	void rejectsUnavailableResource() {
		resource.setAvailable(false);
		when(users.findByUsername("user")).thenReturn(Optional.of(user));
		when(resources.findById(1L)).thenReturn(Optional.of(resource));

		assertThrows(IllegalArgumentException.class, () -> service.create("user", false, request(null)));
		verify(reservations, never()).save(any());
	}

	private ReservationRequest request(ReservationStatus status) {
		return new ReservationRequest(1L, status, LocalDateTime.of(2026, 1, 2, 11, 0),
				LocalDateTime.of(2026, 1, 2, 12, 0));
	}
}