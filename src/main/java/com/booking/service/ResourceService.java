package com.booking.service;

import com.booking.dto.ReourceResponse;
import com.booking.dto.ResourceRequest;
import com.booking.entity.Resource;
import com.booking.exception.ResourceNotFoundException;
import com.booking.repository.ResourceRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ResourceService {
	private final ResourceRepository repository;

	public ResourceService(ResourceRepository repository) { this.repository = repository; }
	public List<ReourceResponse> findAll() { return repository.findAll().stream().map(this::response).toList(); }
	public ReourceResponse findById(Long id) { return response(get(id)); }
	public ReourceResponse create(ResourceRequest request) {
		Resource resource = new Resource();
		apply(resource, request);
		return response(repository.save(resource));
	}
	public ReourceResponse update(Long id, ResourceRequest request) {
		Resource resource = get(id);
		apply(resource, request);
		return response(repository.save(resource));
	}
	public void delete(Long id) { repository.delete(get(id)); }
	private Resource get(Long id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Resource not found: " + id)); }
	private void apply(Resource resource, ResourceRequest request) {
		resource.setName(request.name());
		resource.setDescription(request.description());
		resource.setPrice(request.price());
		if (request.available() != null) resource.setAvailable(request.available());
	}
	private ReourceResponse response(Resource resource) { return new ReourceResponse(resource.getId(), resource.getName(), resource.getDescription(), resource.getPrice(), resource.isAvailable()); }
}
