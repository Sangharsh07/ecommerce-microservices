package common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Published by Inventory Service after processing a reservation. Consumed by
 * Order Service to update order status.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReservationEvent {
	private Long orderId;
	private Long productId;
	private Integer quantity;
    private boolean success;              // true = reserved, false = failed
    private String reason;                // Failure reason (null on success)
}
