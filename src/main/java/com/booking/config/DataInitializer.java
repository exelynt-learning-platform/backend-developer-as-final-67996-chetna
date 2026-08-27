package com.booking.config;

import com.booking.entity.User;
import com.booking.enums.Role;
import com.booking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
	@Bean
	CommandLineRunner seedUsers(UserRepository users, PasswordEncoder encoder) {
		return args -> {
			createIfMissing(users, encoder, "admin", "admin123", Role.ADMIN);
			createIfMissing(users, encoder, "user", "user123", Role.USER);
		};
	}

	private void createIfMissing(UserRepository users, PasswordEncoder encoder, String username, String password, Role role) {
		if (users.findByUsername(username).isEmpty()) {
			User user = new User();
			user.setUsername(username);
			user.setPassword(encoder.encode(password));
			user.setRole(role);
			users.save(user);
		}
	}
}
