package com.example.transfer.entrypoints.rest;

import com.example.transfer.infrastructure.config.TransferSecurityProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final TransferSecurityProperties properties;
	private final JwtEncoder jwtEncoder;

	public AuthController(TransferSecurityProperties properties, JwtEncoder jwtEncoder) {
		this.properties = properties;
		this.jwtEncoder = jwtEncoder;
	}

	@PostMapping("/token")
	@ResponseStatus(HttpStatus.OK)
	public TokenResponse token(@Valid @RequestBody TokenRequest request) {
		var demo = properties.demo();
		if (demo == null || !demo.username().equals(request.username()) || !demo.password().equals(request.password())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
		}

		var now = Instant.now();
		var expiresAt = now.plusSeconds(properties.jwt().ttlSeconds());

		var claims = JwtClaimsSet.builder()
				.issuer(properties.jwt().issuer())
				.issuedAt(now)
				.expiresAt(expiresAt)
				.subject(request.username())
				.claim("scope", "orders:read orders:write")
				.build();

		var headers = JwsHeader.with(MacAlgorithm.HS256).build();
		var tokenValue = jwtEncoder.encode(JwtEncoderParameters.from(headers, claims)).getTokenValue();
		return new TokenResponse(tokenValue, "Bearer", properties.jwt().ttlSeconds());
	}

	public record TokenRequest(
			@NotBlank String username,
			@NotBlank String password
	) {
	}

	public record TokenResponse(
			String accessToken,
			String tokenType,
			long expiresInSeconds
	) {
	}
}
