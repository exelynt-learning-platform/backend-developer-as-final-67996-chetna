package com.booking.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

@Service
public class JwtService {
	private final SecretKey key;
	private final long expiration;

	public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") long expiration) {
		if (secret == null || secret.isBlank()) {
			throw new IllegalStateException("JWT_SECRET must be set to a secure value");
		}
		if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
			throw new IllegalStateException("JWT_SECRET must be at least 32 bytes long");
		}
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expiration = expiration;
	}

	public String generateToken(UserDetails user) {
		return generateToken(user.getUsername(), user.getAuthorities());
	}

	public String generateToken(Authentication authentication) {
		return generateToken(authentication.getName(), authentication.getAuthorities());
	}

	private String generateToken(String username, Collection<? extends GrantedAuthority> authorities) {
		JwtBuilder builder = Jwts.builder().subject(username);
		List<String> authorityNames = authorities.stream().map(GrantedAuthority::getAuthority).toList();
		builder.claim("authorities", authorityNames);
		return builder
				.issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(key).compact();
	}

	public String username(String token) {
		String username = claims(token).getSubject();
		if (username == null || username.isBlank()) throw new IllegalArgumentException("Token subject is missing");
		return username;
	}
	public List<String> authorities(String token) {
		Object value = claims(token).get("authorities");
		if (!(value instanceof Collection<?> values) || values.stream().anyMatch(authority -> !(authority instanceof String))) {
			throw new IllegalArgumentException("Token authorities are invalid");
		}
		return values.stream().map(String.class::cast).toList();
	}
	public boolean valid(String token, UserDetails user) {
		Date expirationDate = claims(token).getExpiration();
		return expirationDate != null && username(token).equals(user.getUsername()) && !expirationDate.before(new Date());
	}
	private Claims claims(String token) {
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
	}
}
