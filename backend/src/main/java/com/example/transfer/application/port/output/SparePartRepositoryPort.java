package com.example.transfer.application.port.output;

import com.example.transfer.domain.model.SparePart;

import java.util.List;
import java.util.Optional;

public interface SparePartRepositoryPort {
	Optional<SparePart> findById(String sparePartId);
	List<SparePart> findAll();
}

