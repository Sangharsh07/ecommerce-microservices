package event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import entity.Order;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEventPublisherImpl implements OrderEventPublisher {

    @Override
    public void publishInventoryReserveEvent(Order order) {
        log.info("[STUB] Publishing inventory reserve event for order: {}", order.getId());
        // RabbitMQ implementation in Section 9
    }

    @Override
    public void publishOrderCreatedEvent(Order order) {
        log.info("[STUB] Publishing order created event for order: {}", order.getId());
        // Kafka implementation in Section 10
    }
}