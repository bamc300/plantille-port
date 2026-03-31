package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataWorkOrderTypeRepository extends JpaRepository<WorkOrderTypeJpaEntity, String> {
}

