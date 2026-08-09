package consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import service.InventoryService;

/**
 * Consumes inventory-related events from RabbitMQ. Full queue/exchange
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventConsumer {
	private final InventoryService inventoryService;

	@RabbitListener(queues = "inventory.reserve.queue")
	public void handleReserveEvent(String message) {
		log.info("Received reserve event: {}", message);
		// Full deserialization and processing here
	}
}
