package com.booking.controller;

import com.booking.dto.LoginRequest;
import com.booking.dto.LoginResponse;
import com.booking.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
	private final AuthService service;
	public AuthController(AuthService service) { this.service = service; }
	@PostMapping("/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request) { return service.login(request); }
}
