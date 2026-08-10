package common.event;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Published by Order Service when a new order is created. Consumed by Inventory
 * Service to reserve stock.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {
	public static final String OrderItemEvent = null;
	private Long orderId;
	private Long userId;
	private List<OrderItemsEvent> items;
	private BigDecimal totalAmount;
	private String createdAt;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class OrderItemsEvent {
		private Long productId;
		private String productName;
		private BigDecimal productPrice;
		private Integer quantity;
	}
}