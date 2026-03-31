package com.example.transfer.entrypoints.rest;

import com.example.transfer.application.port.input.ChangeOrderStatusUseCase;
import com.example.transfer.application.port.input.CreateOrderUseCase;
import com.example.transfer.application.port.input.GetOrderUseCase;
import com.example.transfer.application.port.input.ListOrdersUseCase;
import com.example.transfer.application.usecase.command.ChangeOrderStatusCommand;
import com.example.transfer.application.usecase.command.CreateOrderCommand;
import com.example.transfer.entrypoints.rest.dto.ChangeStatusRequest;
import com.example.transfer.entrypoints.rest.dto.CreateOrderRequest;
import com.example.transfer.entrypoints.rest.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoint REST (adaptador de entrada).
 *
 * Regla de oro para entrevista:
 * - Este paquete solo conoce DTOs HTTP y casos de uso (puertos de entrada).
 * - No conoce JPA, SQL, ni detalles de infraestructura.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {
	private final CreateOrderUseCase createOrderUseCase;
	private final ChangeOrderStatusUseCase changeOrderStatusUseCase;
	private final GetOrderUseCase getOrderUseCase;
	private final ListOrdersUseCase listOrdersUseCase;

	public OrderController(
			CreateOrderUseCase createOrderUseCase,
			ChangeOrderStatusUseCase changeOrderStatusUseCase,
			GetOrderUseCase getOrderUseCase,
			ListOrdersUseCase listOrdersUseCase
	) {
		this.createOrderUseCase = createOrderUseCase;
		this.changeOrderStatusUseCase = changeOrderStatusUseCase;
		this.getOrderUseCase = getOrderUseCase;
		this.listOrdersUseCase = listOrdersUseCase;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
		var command = new CreateOrderCommand(
				request.customerReference(),
				request.originCity(),
				request.originAddressLine(),
				request.destinationCity(),
				request.destinationAddressLine()
		);

		return OrderResponse.fromDomain(createOrderUseCase.create(command));
	}

	@GetMapping
	public List<OrderResponse> list() {
		return listOrdersUseCase.listAll().stream().map(OrderResponse::fromDomain).toList();
	}

	@GetMapping("/{orderId}")
	public OrderResponse get(@PathVariable String orderId) {
		return OrderResponse.fromDomain(getOrderUseCase.getById(orderId));
	}

	@PatchMapping("/{orderId}/status")
	public OrderResponse changeStatus(@PathVariable String orderId, @Valid @RequestBody ChangeStatusRequest request) {
		var command = new ChangeOrderStatusCommand(orderId, request.nextStatus());
		return OrderResponse.fromDomain(changeOrderStatusUseCase.changeStatus(command));
	}
}

