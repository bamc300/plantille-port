package com.example.transfer.entrypoints.rest;

import com.example.transfer.application.port.input.ChangeOrderStatusUseCase;
import com.example.transfer.application.port.input.CreateOrderUseCase;
import com.example.transfer.application.port.input.GetOrderUseCase;
import com.example.transfer.application.port.input.ListOrdersUseCase;
import com.example.transfer.domain.model.Location;
import com.example.transfer.domain.model.OrderStatus;
import com.example.transfer.domain.model.ShipmentOrder;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(RestExceptionHandler.class)
class OrderControllerTest {
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CreateOrderUseCase createOrderUseCase;
	@MockitoBean
	private ChangeOrderStatusUseCase changeOrderStatusUseCase;
	@MockitoBean
	private GetOrderUseCase getOrderUseCase;
	@MockitoBean
	private ListOrdersUseCase listOrdersUseCase;

	@Test
	void create_returns_201_and_order_payload() throws Exception {
		var now = Instant.parse("2026-01-01T00:00:00Z");
		Mockito.when(createOrderUseCase.create(any())).thenReturn(new ShipmentOrder(
				"order-1",
				"REF-123",
				new Location("Bogotá", "Calle 100"),
				new Location("Cali", "Calle 200"),
				OrderStatus.CREATED,
				now,
				now
		));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerReference": "REF-123",
								  "originCity": "Bogotá",
								  "originAddressLine": "Calle 100",
								  "destinationCity": "Cali",
								  "destinationAddressLine": "Calle 200"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value("order-1"))
				.andExpect(jsonPath("$.status").value("CREATED"));
	}

	@Test
	void list_returns_orders() throws Exception {
		var now = Instant.parse("2026-01-01T00:00:00Z");
		Mockito.when(listOrdersUseCase.listAll()).thenReturn(List.of(new ShipmentOrder(
				"order-1",
				"REF-123",
				new Location("Bogotá", "Calle 100"),
				new Location("Cali", "Calle 200"),
				OrderStatus.CREATED,
				now,
				now
		)));

		mockMvc.perform(get("/api/orders"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value("order-1"));
	}
}
