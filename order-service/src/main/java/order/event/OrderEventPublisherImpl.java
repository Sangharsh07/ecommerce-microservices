package order.event;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import common.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import order.entity.Order;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEventPublisherImpl implements OrderEventPublisher {

	private final RabbitTemplate rabbitTemplate;
	private final ObjectMapper objectMapper;

	@Override
	public void publishInventoryReserveEvent(Order order) {
		log.info("[STUB] Publishing inventory reserve event for order: {}", order.getId());
		try {
			// Convert Order Entity to OrderCreatedEvent DTO
			OrderCreatedEvent event = OrderCreatedEvent.builder().orderId(order.getId()).userId(order.getUserId())
					.totalAmount(order.getTotalAmount()).createdAt(order.getCreatedAt().toString())
					.items(order.getItems().stream()
							.map((item) -> OrderCreatedEvent.OrderItemsEvent.builder().productId(item.getProductId())
									.productName(item.getProductName()).productPrice(item.getProductPrice()).build())
							.toList())
					.build();

			// Serialize to JSON
			String json = objectMapper.writeValueAsString(event);

			// Publish to RabbitMQ exchange with routing key
			rabbitTemplate.convertAndSend("inventory.exchange", // exchange name
					"inventory.reserve", // routing key
					json); // message body (JSON string)

			log.info("Published inventory reserve event to RabbitMQ " + "for order: {}", order.getId());

		} catch (JsonProcessingException e) {
			log.error("Failed to serialize order event for order: {}", order.getId(), e);
			throw new RuntimeException("Failed to publish order event", e);
		}
	}

	@Override
	public void publishOrderCreatedEvent(Order order) {
		log.info("[STUB] Publishing order created event for order: {}", order.getId());
		// Kafka implementation in Section 10
		
        log.info("[STUB] Will publish to Kafka in Section 10. Order: {}",
                order.getId());
	}
}