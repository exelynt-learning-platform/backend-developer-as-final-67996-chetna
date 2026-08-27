package com.booking.config;

import com.booking.entity.User;
import com.booking.enums.Role;
import com.booking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class DataInitializer {
	@Bean
	CommandLineRunner seedUsers(UserRepository users, PasswordEncoder encoder,
			@Value("${seed.admin.username:}") String adminUsername,
			@Value("${seed.admin.password:}") String adminPassword,
			@Value("${seed.user.username:}") String userUsername,
			@Value("${seed.user.password:}") String userPassword) {
		return args -> {
			createIfMissing(users, encoder, adminUsername, adminPassword, Role.ADMIN);
			createIfMissing(users, encoder, userUsername, userPassword, Role.USER);
		};
	}

	private void createIfMissing(UserRepository users, PasswordEncoder encoder, String username, String password, Role role) {
		if (username != null && !username.isBlank() && password != null && !password.isBlank()) {
			if (users.findByUsername(username).isEmpty()) {
				User user = new User();
				user.setUsername(username);
				user.setPassword(encoder.encode(password));
				user.setRole(role);
				users.save(user);
			}
		}
	}
}
