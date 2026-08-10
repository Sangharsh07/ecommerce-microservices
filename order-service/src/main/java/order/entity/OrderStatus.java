package order.entity;

public enum OrderStatus {
    PENDING,     // Order created, awaiting inventory confirmation
    CONFIRMED,   // Inventory reserved successfully
    SHIPPED,     // Order has been shipped (future enhancement)
    CANCELLED    // Order was cancelled (e.g., insufficient stock)
}