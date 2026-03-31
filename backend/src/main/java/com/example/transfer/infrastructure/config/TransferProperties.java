package com.example.transfer.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "transfer")
public record TransferProperties(
		Persistence persistence
) {
	public record Persistence(
			PersistenceType type
	) {
	}

	public enum PersistenceType {
		INMEMORY,
		JPA
	}
}

