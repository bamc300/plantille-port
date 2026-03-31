package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataSparePartRepository extends JpaRepository<SparePartJpaEntity, String> {
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from SparePartJpaEntity p where p.id in :ids")
	List<SparePartJpaEntity> findAllByIdInForUpdate(@Param("ids") List<String> ids);
}

