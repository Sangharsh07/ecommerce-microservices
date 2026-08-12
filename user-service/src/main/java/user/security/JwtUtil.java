package user.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
/**
 * Handles JWT creation and validation.
 * Uses HMAC-SHA256: same secret must be configured in all services.
 */
@Component
public class JwtUtil {

	@Value("${jwt.secret}")
	private String secret;

	@Value("${jwt.expiration-ms}")
	private long expirationMs;

	// Converts the configured string secret into a cryptographic key
	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	/**
	 * Creates a JWT containing the user ID and role. The token is signed with
	 * HMAC-SHA256 to prevent tampering.
	 */

	public String generateToken(Long userId, String email, String role) {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + expirationMs);

		return Jwts.builder().subject(String.valueOf(userId)) // "sub" claim: who this token represents
				.claim("email", email) // Custom claim: user email
				.claim("role", role) // Custom claim: user role
				.issuedAt(now) // "iat" claim: when token was created
				.expiration(expiry) // "exp" claim: when token expires
				.signWith(getSigningKey()) // Signs with HMAC-SHA256
				.compact(); // Produces the token string
	}

	/**
	 * Extracts all claims from a token. Throws JwtException if the token is
	 * invalid, expired, or tampered.
	 */

	public Claims extractAllClaims(String token) {
		return Jwts.parser().verifyWith(getSigningKey()) // Verifies signature
				.build().parseSignedClaims(token) // Parses and validates
				.getPayload(); // Returns the claims body
	}

	public String extractUserId(String token) {
		return extractAllClaims(token).getSubject();
	}

	// Token Validation Checker
	public boolean isTokenValid(String token) {
		try {
			extractAllClaims(token);
			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;  // Expired, tampered, or malformed
		}
	}
}
