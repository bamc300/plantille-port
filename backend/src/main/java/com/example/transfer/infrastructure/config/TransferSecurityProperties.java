package com.example.transfer.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "transfer.security")
public record TransferSecurityProperties(
		Jwt jwt,
		Demo demo
) {
	public record Jwt(
			String secret,
			String issuer,
			long ttlSeconds
	) {
	}

	public record Demo(
			String username,
			String password
	) {
	}
}

