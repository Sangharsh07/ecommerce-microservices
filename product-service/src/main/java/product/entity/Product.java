package product.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@Data // Lombok: generates getters, setters, toString, equals, hashCode
@NoArgsConstructor // Lombok: generates no-args constructor
@AllArgsConstructor // Lombok: generates all-args constructor
@Builder // Lombok: generates builder pattern for clean object creation
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id; // Auto-increment primary key

	@Column(nullable = false, length = 200)
	private String name; // Product name, max 200 chars

	@Column(length = 2000)
	private String description; // Optional product description

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price; // Decimal price, 10 digits, 2 decimal places

	@Column(nullable = false)
	private Integer quantity; // Current stock quantity (denormalized for read speed)

	@Column(nullable = false, length = 100)
	private String category; // Product category (e.g., "Electronics", "Clothing")

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt; // Auto-set on creation, never updated

	@Column(name = "updated_at")
	private LocalDateTime updatedAt; // Auto-set on every update

	// JPA lifecycle callback: called before entity is first persisted
	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now(ZoneId.systemDefault());;
		updatedAt = LocalDateTime.now(ZoneId.systemDefault());;
	}

	// JPA lifecycle callback: called before entity is updated
	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now(ZoneId.systemDefault());
	}
}