package com.example.transfer.entrypoints.rest;

import com.example.transfer.application.port.input.CreateWorkOrderUseCase;
import com.example.transfer.application.port.input.GetWorkOrderUseCase;
import com.example.transfer.application.port.input.ListWorkOrdersUseCase;
import com.example.transfer.application.usecase.command.CreateWorkOrderCommand;
import com.example.transfer.entrypoints.rest.dto.CreateWorkOrderRequest;
import com.example.transfer.entrypoints.rest.dto.WorkOrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {
	private final CreateWorkOrderUseCase createWorkOrderUseCase;
	private final GetWorkOrderUseCase getWorkOrderUseCase;
	private final ListWorkOrdersUseCase listWorkOrdersUseCase;

	public WorkOrderController(
			CreateWorkOrderUseCase createWorkOrderUseCase,
			GetWorkOrderUseCase getWorkOrderUseCase,
			ListWorkOrdersUseCase listWorkOrdersUseCase
	) {
		this.createWorkOrderUseCase = createWorkOrderUseCase;
		this.getWorkOrderUseCase = getWorkOrderUseCase;
		this.listWorkOrdersUseCase = listWorkOrdersUseCase;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public WorkOrderResponse create(@Valid @RequestBody CreateWorkOrderRequest request) {
		var command = new CreateWorkOrderCommand(
				request.vehicleId(),
				request.workOrderTypeId(),
				request.items().stream().map(i -> new CreateWorkOrderCommand.Item(i.sparePartId(), i.quantity())).toList()
		);
		return WorkOrderResponse.fromDomain(createWorkOrderUseCase.create(command));
	}

	@GetMapping
	public List<WorkOrderResponse> list() {
		return listWorkOrdersUseCase.listAll().stream().map(WorkOrderResponse::fromDomain).toList();
	}

	@GetMapping("/{workOrderId}")
	public WorkOrderResponse get(@PathVariable String workOrderId) {
		return WorkOrderResponse.fromDomain(getWorkOrderUseCase.getById(workOrderId));
	}
}

