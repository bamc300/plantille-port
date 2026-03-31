package com.example.transfer.entrypoints.rest;

import com.example.transfer.application.port.output.SparePartRepositoryPort;
import com.example.transfer.application.port.output.VehicleRepositoryPort;
import com.example.transfer.application.port.output.WorkOrderTypeRepositoryPort;
import com.example.transfer.entrypoints.rest.dto.SparePartResponse;
import com.example.transfer.entrypoints.rest.dto.VehicleResponse;
import com.example.transfer.entrypoints.rest.dto.WorkOrderTypeResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {
	private final VehicleRepositoryPort vehicleRepository;
	private final WorkOrderTypeRepositoryPort workOrderTypeRepository;
	private final SparePartRepositoryPort sparePartRepository;

	public CatalogController(
			VehicleRepositoryPort vehicleRepository,
			WorkOrderTypeRepositoryPort workOrderTypeRepository,
			SparePartRepositoryPort sparePartRepository
	) {
		this.vehicleRepository = vehicleRepository;
		this.workOrderTypeRepository = workOrderTypeRepository;
		this.sparePartRepository = sparePartRepository;
	}

	@GetMapping("/vehicles")
	public List<VehicleResponse> vehicles() {
		return vehicleRepository.findAll().stream().map(VehicleResponse::fromDomain).toList();
	}

	@GetMapping("/work-order-types")
	public List<WorkOrderTypeResponse> workOrderTypes() {
		return workOrderTypeRepository.findAll().stream().map(WorkOrderTypeResponse::fromDomain).toList();
	}

	@GetMapping("/spare-parts")
	public List<SparePartResponse> spareParts() {
		return sparePartRepository.findAll().stream().map(SparePartResponse::fromDomain).toList();
	}
}

