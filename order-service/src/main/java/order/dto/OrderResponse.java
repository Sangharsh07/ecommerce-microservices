package order.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {
	private Long id;
	private Long userId;
	private String status;
	private BigDecimal totalAmount;
	private LocalDateTime createdAt;
	private List<OrderItemResponse> items;

	@Data
	@Builder
	public static class OrderItemResponse {
		private Long productId;
		private String productName;
		private BigDecimal productPrice;
		private Integer quantity;
		private BigDecimal totalPrice;
	}
}