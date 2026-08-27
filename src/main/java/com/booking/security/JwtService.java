package com.booking.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;
import java.util.function.Function;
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
		Map<String, Object> claims = new HashMap<>();
		if (!authorities.isEmpty()) claims.put("role", authorities.iterator().next().getAuthority());
		return Jwts.builder().claims(claims).subject(username)
				.issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(key).compact();
	}

	public String username(String token) { return claim(token, Claims::getSubject); }
	public boolean valid(String token, UserDetails user) {
		return username(token).equals(user.getUsername()) && !claim(token, Claims::getExpiration).before(new Date());
	}
	private <T> T claim(String token, Function<Claims, T> resolver) {
		return resolver.apply(Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload());
	}
}
