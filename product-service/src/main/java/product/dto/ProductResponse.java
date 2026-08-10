package product.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

// Response DTO — returned to clients
@Data
@Builder
public class ProductResponse {
	private Long id;
	private String name;
	private String description;
	private BigDecimal price;
	private Integer quantity;
	private String category;
}