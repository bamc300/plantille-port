package com.example.transfer.entrypoints.rest;

import com.example.transfer.application.port.input.CreateWorkOrderUseCase;
import com.example.transfer.application.port.input.GetWorkOrderUseCase;
import com.example.transfer.application.port.input.ListWorkOrdersUseCase;
import com.example.transfer.domain.exception.VehicleInactiveException;
import com.example.transfer.domain.model.WorkOrder;
import com.example.transfer.domain.model.WorkOrderItem;
import com.example.transfer.domain.model.WorkOrderStatus;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = WorkOrderController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(RestExceptionHandler.class)
class WorkOrderControllerTest {
	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CreateWorkOrderUseCase createWorkOrderUseCase;
	@MockitoBean
	private GetWorkOrderUseCase getWorkOrderUseCase;
	@MockitoBean
	private ListWorkOrdersUseCase listWorkOrdersUseCase;

	@Test
	void create_returns_201_and_work_order_payload() throws Exception {
		var now = Instant.parse("2026-01-01T00:00:00Z");
		Mockito.when(createWorkOrderUseCase.create(any())).thenReturn(new WorkOrder(
				"wo-1",
				"OT-20260101-0001",
				WorkOrderStatus.ABIERTA,
				"veh-1",
				"ABC-123",
				"type-1",
				"MANTENIMIENTO",
				List.of(new WorkOrderItem("sp-1", "REP-ACEITE", "Aceite", 2, new BigDecimal("50.00"))),
				now,
				"admin"
		));

		mockMvc.perform(post("/api/work-orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "vehicleId": "veh-1",
								  "workOrderTypeId": "type-1",
								  "items": [
								    { "sparePartId": "sp-1", "quantity": 2 }
								  ]
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value("wo-1"))
				.andExpect(jsonPath("$.number").value("OT-20260101-0001"))
				.andExpect(jsonPath("$.status").value("ABIERTA"))
				.andExpect(jsonPath("$.items[0].sparePartSku").value("REP-ACEITE"));
	}

	@Test
	void create_when_vehicle_inactive_returns_409() throws Exception {
		Mockito.when(createWorkOrderUseCase.create(any())).thenThrow(new VehicleInactiveException("veh-1"));

		mockMvc.perform(post("/api/work-orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "vehicleId": "veh-1",
								  "workOrderTypeId": "type-1",
								  "items": [
								    { "sparePartId": "sp-1", "quantity": 1 }
								  ]
								}
								"""))
				.andExpect(status().isConflict());
	}
}

