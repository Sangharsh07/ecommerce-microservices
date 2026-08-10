package order.event;

import order.entity.Order;

public interface OrderEventPublisher {
    void publishInventoryReserveEvent(Order order);
    void publishOrderCreatedEvent(Order order);
}