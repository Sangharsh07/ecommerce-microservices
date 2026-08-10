package product.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

// Request DTO — for creating/updating products
@Data
public class ProductRequest {

	@NotBlank(message = "Product name is required")
	@Size(max = 200, message = "Name must not exceed 200 characters")
	private String name;

	@Size(max = 2000, message = "Description must not exceed 2000 characters")
	private String description;

	@NotNull(message = "Price is required")
	@DecimalMin(value = "0.01", message = "Price must be greater than zero")
	private BigDecimal price;

	@NotNull(message = "Category is required")
	@NotBlank(message = "Category is required")
	private String category;
	
	@NotNull(message = "quantity is required")
	@NotBlank(message = "quantity is required")
	private Integer quantity;

}