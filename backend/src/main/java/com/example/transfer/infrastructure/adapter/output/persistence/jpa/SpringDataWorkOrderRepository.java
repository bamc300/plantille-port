package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataWorkOrderRepository extends JpaRepository<WorkOrderJpaEntity, String> {
	@Override
	@EntityGraph(attributePaths = {"vehicle", "type", "items", "items.sparePart"})
	Optional<WorkOrderJpaEntity> findById(String id);

	@EntityGraph(attributePaths = {"vehicle", "type", "items", "items.sparePart"})
	List<WorkOrderJpaEntity> findAllByOrderByCreatedAtDesc();
}

