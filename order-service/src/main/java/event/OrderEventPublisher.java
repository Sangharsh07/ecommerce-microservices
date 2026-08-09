package event;

import entity.Order;

public interface OrderEventPublisher {
    void publishInventoryReserveEvent(Order order);
    void publishOrderCreatedEvent(Order order);
}