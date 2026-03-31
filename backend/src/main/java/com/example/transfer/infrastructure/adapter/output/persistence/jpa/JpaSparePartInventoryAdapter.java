package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import com.example.transfer.application.port.output.SparePartInventoryPort;
import com.example.transfer.domain.exception.InsufficientStockException;
import com.example.transfer.domain.exception.SparePartNotFoundException;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class JpaSparePartInventoryAdapter implements SparePartInventoryPort {
	private final SpringDataSparePartRepository repository;

	public JpaSparePartInventoryAdapter(SpringDataSparePartRepository repository) {
		this.repository = Objects.requireNonNull(repository, "repository");
	}

	@Override
	public List<ReservedSparePart> reserveStock(List<StockReservation> reservations) {
		Objects.requireNonNull(reservations, "reservations");
		if (reservations.isEmpty()) {
			throw new IllegalArgumentException("reservations must not be empty");
		}

		var requestedById = new HashMap<String, Integer>();
		for (var r : reservations) {
			requestedById.merge(r.sparePartId(), r.quantity(), Integer::sum);
		}

		var ids = List.copyOf(requestedById.keySet());
		var parts = repository.findAllByIdInForUpdate(ids);

		var foundIds = parts.stream().filter(SparePartJpaEntity::isActive).map(SparePartJpaEntity::getId).collect(java.util.stream.Collectors.toSet());
		var missing = ids.stream().filter(id -> !foundIds.contains(id)).toList();
		if (!missing.isEmpty()) {
			throw new SparePartNotFoundException(missing);
		}

		var issues = parts.stream()
				.filter(SparePartJpaEntity::isActive)
				.map(p -> {
					var requested = requestedById.getOrDefault(p.getId(), 0);
					if (p.getStockQuantity() < requested) {
						return new InsufficientStockException.StockIssue(p.getId(), p.getSku(), requested, p.getStockQuantity());
					}
					return null;
				})
				.filter(Objects::nonNull)
				.toList();

		if (!issues.isEmpty()) {
			throw new InsufficientStockException(issues);
		}

		for (var part : parts) {
			if (!part.isActive()) {
				continue;
			}
			var requested = requestedById.getOrDefault(part.getId(), 0);
			part.setStockQuantity(part.getStockQuantity() - requested);
		}

		repository.saveAll(parts);

		return parts.stream()
				.filter(SparePartJpaEntity::isActive)
				.map(p -> new ReservedSparePart(
						p.getId(),
						p.getSku(),
						p.getName(),
						requestedById.getOrDefault(p.getId(), 0),
						p.getAverageUnitCost()
				))
				.toList();
	}
}

