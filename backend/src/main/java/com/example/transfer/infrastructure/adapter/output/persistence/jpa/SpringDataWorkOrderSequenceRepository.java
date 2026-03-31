package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface SpringDataWorkOrderSequenceRepository extends JpaRepository<WorkOrderDailySequenceJpaEntity, LocalDate> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select s from WorkOrderDailySequenceJpaEntity s where s.date = :date")
	Optional<WorkOrderDailySequenceJpaEntity> findByDateForUpdate(@Param("date") LocalDate date);
}

