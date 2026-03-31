package com.example.transfer.infrastructure.config;

import com.example.transfer.application.port.input.ChangeOrderStatusUseCase;
import com.example.transfer.application.port.input.CreateOrderUseCase;
import com.example.transfer.application.port.input.GetOrderUseCase;
import com.example.transfer.application.port.input.ListOrdersUseCase;
import com.example.transfer.application.port.output.IdGeneratorPort;
import com.example.transfer.application.port.output.OrderRepositoryPort;
import com.example.transfer.application.usecase.ChangeOrderStatusService;
import com.example.transfer.application.usecase.CreateOrderService;
import com.example.transfer.application.usecase.GetOrderService;
import com.example.transfer.application.usecase.ListOrdersService;
import com.example.transfer.domain.model.Location;
import com.example.transfer.domain.model.ShipmentOrder;
import com.example.transfer.infrastructure.adapter.output.id.UuidIdGeneratorAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.JpaOrderRepositoryAdapter;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataOrderRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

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
