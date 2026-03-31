package com.example.transfer.infrastructure.adapter.output.id;

import com.example.transfer.application.port.output.IdGeneratorPort;

import java.util.UUID;

public class UuidIdGeneratorAdapter implements IdGeneratorPort {
	@Override
	public String newId() {
		return UUID.randomUUID().toString();
	}
}

