package com.alpha.authenticationservice.util;

import java.util.Date;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;

@Component
public class JwtUtil {

	@Value("${jwt.secret}")
	private String secret;

	@Value("${jwt.expiration}")
	private long expiration;

	private SecretKey getSigningKey() {
		byte[] keyBytes = Decoders.BASE64.decode(secret);
		return Keys.hmacShaKeyFor(keyBytes);
	}

	public String generateToken(int userId, String email, String userRole) {

		Date currentDate = new Date();

		Date expirationDate = new Date(currentDate.getTime() + expiration);

		return Jwts.builder().subject(email).claim("userId", userId).claim("role", userRole).issuedAt(currentDate)
				.expiration(expirationDate).signWith(getSigningKey()).compact();
	}

	public String extractEmail(String token) {

		return extractAllClaims(token).getSubject();
	}

	public int extractUserId(String token) {

		return extractAllClaims(token).get("userId", Integer.class);
	}

	private Claims extractAllClaims(String token) {

		return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
	}

	public boolean validateToken(String token) {

		try {
			extractAllClaims(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}
}