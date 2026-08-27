package com.booking.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.booking.dto.ReservationRequest;
import com.booking.dto.ReservationResponse;
import com.booking.entity.Reservation;
import com.booking.entity.Resource;
import com.booking.entity.User;
import com.booking.enums.ReservationStatus;
import com.booking.exception.ResourceNotFoundException;
import com.booking.repository.ReservationRepository;
import com.booking.repository.ResourceRepository;
import com.booking.repository.UserRepository;

@Service
public class ReservationService {
	private static final Map<String, String> SORTABLE_FIELDS = Map.of(
			"id", "id",
			"price", "price",
			"status", "status",
			"startTime", "startTime",
			"endTime", "endTime");
	private final ReservationRepository reservations;
	private final ResourceRepository resources;
	private final UserRepository users;

	public ReservationService(ReservationRepository reservations, ResourceRepository resources, UserRepository users) {
		this.reservations = reservations;
		this.resources = resources;
		this.users = users;
	}

	public Page<ReservationResponse> find(String username, boolean admin, ReservationStatus status, BigDecimal minPrice,
			BigDecimal maxPrice, int page, int size, String sort) {
		if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");
		if ((minPrice != null && minPrice.signum() < 0)
        		|| (maxPrice != null && maxPrice.signum() < 0)) {
    			throw new IllegalArgumentException("Price filters must not be negative");
		}
		if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
			throw new IllegalArgumentException("minPrice must not be greater than maxPrice");
		}
		Sort ordering = parseSort(sort);
		Specification<Reservation> specification = (root, query, builder) -> builder.conjunction();
		if (!admin) specification = specification.and((root, query, builder) -> builder.equal(root.join("user").get("username"), username));
		if (status != null) specification = specification.and((root, query, builder) -> builder.equal(root.get("status"), status));
		if (minPrice != null) specification = specification.and((root, query, builder) -> builder.greaterThanOrEqualTo(root.get("price"), minPrice));
		if (maxPrice != null) specification = specification.and((root, query, builder) -> builder.lessThanOrEqualTo(root.get("price"), maxPrice));
		return reservations.findAll(specification, PageRequest.of(page, size, ordering)).map(this::response);
	}

	private Sort parseSort(String sort) {
		if (sort == null || sort.isBlank()) return Sort.unsorted();
		Sort ordering = Sort.unsorted();
		for (String clause : sort.split(";")) {
			String[] parts = clause.trim().split(",", -1);
			if (parts.length < 1 || parts.length > 2 || parts[0].isBlank()) {
				throw new IllegalArgumentException("Invalid sort format");
			}
			String property = SORTABLE_FIELDS.get(parts[0].trim());
			if (property == null) throw new IllegalArgumentException("Invalid sort field");
			Sort.Direction direction = Sort.Direction.ASC;
			if (parts.length == 2) {
				String value = parts[1].trim();
				if (value.equalsIgnoreCase("desc") || value.equalsIgnoreCase("descending")) {
					direction = Sort.Direction.DESC;
				} else if (!value.equalsIgnoreCase("asc") && !value.equalsIgnoreCase("ascending")) {
					throw new IllegalArgumentException("Invalid sort direction");
				}
			}
			ordering = ordering.and(Sort.by(direction, property));
		}
		return ordering;
	}

	public ReservationResponse create(String username, boolean admin, ReservationRequest request) {
		User user = user(username);
		Resource resource = resource(request.resourceId());
		validateTimes(request.startTime(), request.endTime());
		if (!resource.isAvailable()) throw new IllegalArgumentException("Resource is not available");
		Reservation reservation = new Reservation();
		reservation.setUser(user);
		reservation.setResource(resource);
		reservation.setPrice(resource.getPrice());
		ReservationStatus status = ReservationStatus.PENDING;
		if (admin && request.status() != null) status = request.status();
		reservation.setStatus(status);
		reservation.setStartTime(request.startTime());
		reservation.setEndTime(request.endTime());
		return response(reservations.save(reservation));
	}

	public ReservationResponse update(Long id, ReservationRequest request) {
		Reservation reservation = get(id);
		Resource resource = resource(request.resourceId());
		validateTimes(request.startTime(), request.endTime());
		reservation.setResource(resource);
		reservation.setPrice(resource.getPrice());
		reservation.setStartTime(request.startTime());
		reservation.setEndTime(request.endTime());
		if (request.status() != null) reservation.setStatus(request.status());
		return response(reservations.save(reservation));
	}

	public void delete(Long id) { reservations.delete(get(id)); }
	private Reservation get(Long id) { return reservations.findById(id).orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + id)); }
	private User user(String username) { return users.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found")); }
	private Resource resource(Long id) { return resources.findById(id).orElseThrow(() -> new ResourceNotFoundException("Resource not found: " + id)); }
	private void validateTimes(LocalDateTime start, LocalDateTime end) { if (!end.isAfter(start)) throw new IllegalArgumentException("endTime must be after startTime"); }
	private ReservationResponse response(Reservation reservation) { return new ReservationResponse(reservation.getId(), reservation.getResource().getId(), reservation.getResource().getName(), reservation.getUser().getUsername(), reservation.getPrice(), reservation.getStatus(), reservation.getStartTime(), reservation.getEndTime()); }
}
