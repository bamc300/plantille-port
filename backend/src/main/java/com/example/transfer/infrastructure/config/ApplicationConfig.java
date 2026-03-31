package com.example.transfer.infrastructure.config;

import com.example.transfer.application.port.input.ChangeOrderStatusUseCase;
import com.example.transfer.application.port.input.CreateOrderUseCase;
import com.example.transfer.application.port.input.CreateWorkOrderUseCase;
import com.example.transfer.application.port.input.GetOrderUseCase;
import com.example.transfer.application.port.input.GetWorkOrderUseCase;
import com.example.transfer.application.port.input.ListOrdersUseCase;
import com.example.transfer.application.port.input.ListWorkOrdersUseCase;
import com.example.transfer.application.port.output.CurrentUserPort;
import com.example.transfer.application.port.output.IdGeneratorPort;
import com.example.transfer.application.port.output.OrderRepositoryPort;
import com.example.transfer.application.port.output.SparePartInventoryPort;
import com.example.transfer.application.port.output.SparePartRepositoryPort;
import com.example.transfer.application.port.output.VehicleRepositoryPort;
import com.example.transfer.application.port.output.WorkOrderNumberGeneratorPort;
import com.example.transfer.application.port.output.WorkOrderRepositoryPort;
import com.example.transfer.application.port.output.WorkOrderTypeRepositoryPort;
import com.example.transfer.application.usecase.ChangeOrderStatusService;
import com.example.transfer.application.usecase.CreateOrderService;
import com.example.transfer.application.usecase.CreateWorkOrderService;
import com.example.transfer.application.usecase.GetOrderService;
import com.example.transfer.application.usecase.GetWorkOrderService;
import com.example.transfer.application.usecase.ListOrdersService;
import com.example.transfer.application.usecase.ListWorkOrdersService;
import com.example.transfer.domain.model.Location;
import com.example.transfer.domain.model.ShipmentOrder;
import com.example.transfer.infrastructure.adapter.output.id.UuidIdGeneratorAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.JpaOrderRepositoryAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.JpaSparePartInventoryAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.JpaSparePartRepositoryAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.JpaVehicleRepositoryAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.JpaWorkOrderNumberGeneratorAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.JpaWorkOrderRepositoryAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.JpaWorkOrderTypeRepositoryAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataOrderRepository;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataSparePartRepository;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataVehicleRepository;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataWorkOrderRepository;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataWorkOrderSequenceRepository;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataWorkOrderTypeRepository;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SparePartJpaEntity;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.VehicleJpaEntity;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.WorkOrderTypeJpaEntity;
import com.example.transfer.infrastructure.adapter.output.security.SpringSecurityCurrentUserAdapter;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.math.BigDecimal;
import java.time.Clock;

/**
 * Composición de la aplicación (adaptador "de cableado").
 *
 * Para explicar arquitectura hexagonal en entrevista:
 * - Los casos de uso se exponen como puertos de entrada (interfaces) y se implementan como servicios puros.
 * - Los puertos de salida representan dependencias externas (persistencia, IDs, colas, etc.).
 * - Los adaptadores (in-memory / JPA) se seleccionan desde configuración sin contaminar el dominio.
 */
@Configuration
@EnableConfigurationProperties({TransferProperties.class, TransferSecurityProperties.class})
public class ApplicationConfig {
	@Bean
	public Clock clock() {
		return Clock.systemUTC();
	}

	@Bean
	public IdGeneratorPort idGeneratorPort() {
		return new UuidIdGeneratorAdapter();
	}

	@Bean
	public OrderRepositoryPort orderRepositoryPort(TransferProperties properties, SpringDataOrderRepository jpaRepository) {
		if (properties.persistence() != null && properties.persistence().type() == TransferProperties.PersistenceType.JPA) {
			return new JpaOrderRepositoryAdapter(jpaRepository);
		}
		return new InMemoryOrderRepositoryAdapter();
	}

	@Bean
	public VehicleRepositoryPort vehicleRepositoryPort(SpringDataVehicleRepository repository) {
		return new JpaVehicleRepositoryAdapter(repository);
	}

	@Bean
	public WorkOrderTypeRepositoryPort workOrderTypeRepositoryPort(SpringDataWorkOrderTypeRepository repository) {
		return new JpaWorkOrderTypeRepositoryAdapter(repository);
	}

	@Bean
	public SparePartRepositoryPort sparePartRepositoryPort(SpringDataSparePartRepository repository) {
		return new JpaSparePartRepositoryAdapter(repository);
	}

	@Bean
	public SparePartInventoryPort sparePartInventoryPort(SpringDataSparePartRepository repository) {
		return new JpaSparePartInventoryAdapter(repository);
	}

	@Bean
	public WorkOrderNumberGeneratorPort workOrderNumberGeneratorPort(SpringDataWorkOrderSequenceRepository repository) {
		return new JpaWorkOrderNumberGeneratorAdapter(repository);
	}

	@Bean
	public WorkOrderRepositoryPort workOrderRepositoryPort(
			SpringDataWorkOrderRepository repository,
			SpringDataVehicleRepository vehicleRepository,
			SpringDataWorkOrderTypeRepository typeRepository,
			SpringDataSparePartRepository sparePartRepository
	) {
		return new JpaWorkOrderRepositoryAdapter(repository, vehicleRepository, typeRepository, sparePartRepository);
	}

	@Bean
	public CurrentUserPort currentUserPort() {
		return new SpringSecurityCurrentUserAdapter();
	}

	@Bean
	public CreateOrderUseCase createOrderUseCase(OrderRepositoryPort orderRepositoryPort, IdGeneratorPort idGeneratorPort, Clock clock) {
		return new CreateOrderService(orderRepositoryPort, idGeneratorPort, clock);
	}

	@Bean
	public ChangeOrderStatusUseCase changeOrderStatusUseCase(OrderRepositoryPort orderRepositoryPort, Clock clock) {
		return new ChangeOrderStatusService(orderRepositoryPort, clock);
	}

	@Bean
	public GetOrderUseCase getOrderUseCase(OrderRepositoryPort orderRepositoryPort) {
		return new GetOrderService(orderRepositoryPort);
	}

	@Bean
	public ListOrdersUseCase listOrdersUseCase(OrderRepositoryPort orderRepositoryPort) {
		return new ListOrdersService(orderRepositoryPort);
	}

	@Bean
	public CreateWorkOrderUseCase createWorkOrderUseCase(
			VehicleRepositoryPort vehicleRepositoryPort,
			WorkOrderTypeRepositoryPort workOrderTypeRepositoryPort,
			SparePartInventoryPort sparePartInventoryPort,
			WorkOrderNumberGeneratorPort workOrderNumberGeneratorPort,
			WorkOrderRepositoryPort workOrderRepositoryPort,
			IdGeneratorPort idGeneratorPort,
			CurrentUserPort currentUserPort,
			Clock clock
	) {
		return new CreateWorkOrderService(
				vehicleRepositoryPort,
				workOrderTypeRepositoryPort,
				sparePartInventoryPort,
				workOrderNumberGeneratorPort,
				workOrderRepositoryPort,
				idGeneratorPort,
				currentUserPort,
				clock
		);
	}

	@Bean
	public GetWorkOrderUseCase getWorkOrderUseCase(WorkOrderRepositoryPort workOrderRepositoryPort) {
		return new GetWorkOrderService(workOrderRepositoryPort);
	}

	@Bean
	public ListWorkOrdersUseCase listWorkOrdersUseCase(WorkOrderRepositoryPort workOrderRepositoryPort) {
		return new ListWorkOrdersService(workOrderRepositoryPort);
	}

	@Bean
	public ApplicationRunner seedData(OrderRepositoryPort orderRepositoryPort, IdGeneratorPort idGeneratorPort, Clock clock) {
		return args -> {
			if (!orderRepositoryPort.findAll().isEmpty()) {
				return;
			}

			var now = clock.instant();
			orderRepositoryPort.save(ShipmentOrder.create(
					idGeneratorPort.newId(),
					"REF-001",
					new Location("Bogotá", "Calle 100 # 19-61"),
					new Location("Medellín", "Cra 43A # 1-50"),
					now
			));
			orderRepositoryPort.save(ShipmentOrder.create(
					idGeneratorPort.newId(),
					"REF-002",
					new Location("Bogotá", "Autopista Norte # 150"),
					new Location("Cali", "Av. 3N # 20-45"),
					now
			));
		};
	}

	@Bean
	public ApplicationRunner seedWorkOrderData(
			SpringDataVehicleRepository vehicleRepository,
			SpringDataWorkOrderTypeRepository typeRepository,
			SpringDataSparePartRepository sparePartRepository,
			IdGeneratorPort idGeneratorPort
	) {
		return args -> {
			if (vehicleRepository.count() == 0) {
				vehicleRepository.save(new VehicleJpaEntity(idGeneratorPort.newId(), "ABC-123", true));
				vehicleRepository.save(new VehicleJpaEntity(idGeneratorPort.newId(), "XYZ-999", false));
			}

			if (typeRepository.count() == 0) {
				typeRepository.save(new WorkOrderTypeJpaEntity(idGeneratorPort.newId(), "MANTENIMIENTO", true));
				typeRepository.save(new WorkOrderTypeJpaEntity(idGeneratorPort.newId(), "INSPECCION", true));
				typeRepository.save(new WorkOrderTypeJpaEntity(idGeneratorPort.newId(), "TIPO_INACTIVO", false));
			}

			if (sparePartRepository.count() == 0) {
				sparePartRepository.save(new SparePartJpaEntity(idGeneratorPort.newId(), "REP-ACEITE", "Aceite", true, 10, new BigDecimal("50.00")));
				sparePartRepository.save(new SparePartJpaEntity(idGeneratorPort.newId(), "REP-FILTRO", "Filtro", true, 5, new BigDecimal("30.00")));
				sparePartRepository.save(new SparePartJpaEntity(idGeneratorPort.newId(), "REP-BUJIA", "Bujía", true, 2, new BigDecimal("15.00")));
			}
		};
	}

	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/api/**")
						.allowedOrigins("http://localhost:5173")
						.allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
						.allowedHeaders("*");
			}
		};
	}
}
