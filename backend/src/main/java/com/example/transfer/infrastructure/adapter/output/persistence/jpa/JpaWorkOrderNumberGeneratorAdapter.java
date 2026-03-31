package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import com.example.transfer.application.port.output.WorkOrderNumberGeneratorPort;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class JpaWorkOrderNumberGeneratorAdapter implements WorkOrderNumberGeneratorPort {
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

	private final SpringDataWorkOrderSequenceRepository repository;

	public JpaWorkOrderNumberGeneratorAdapter(SpringDataWorkOrderSequenceRepository repository) {
		this.repository = Objects.requireNonNull(repository, "repository");
	}

	@Override
	public String nextOtNumber(Instant now) {
		Objects.requireNonNull(now, "now");
		var date = LocalDate.ofInstant(now, ZoneOffset.UTC);
		var sequence = repository.findByDateForUpdate(date).orElseGet(() -> createAndLock(date));
		sequence.setLastValue(sequence.getLastValue() + 1);
		repository.save(sequence);

		var datePart = date.format(DATE_FORMAT);
		var seqPart = "%04d".formatted(sequence.getLastValue());
		return "OT-%s-%s".formatted(datePart, seqPart);
	}

	private WorkOrderDailySequenceJpaEntity createAndLock(LocalDate date) {
		try {
			repository.saveAndFlush(new WorkOrderDailySequenceJpaEntity(date, 0));
		} catch (DataIntegrityViolationException ignored) {
		}
		return repository.findByDateForUpdate(date).orElseThrow();
	}
}

