package inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "inventory", uniqueConstraints = { @UniqueConstraint(columnNames = "productId") })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private Long productId; // References Product Service (no FK)

	@Column(nullable = false)
	private Integer availableQuantity; // Current available stock

	@Column(nullable = false)
	private Integer reservedQuantity; // Quantity reserved by pending orders

	@Version // JPA optimistic locking: auto-managed version
	private Long version; // Incremented by JPA on every update

	/**
	 * Total physical stock = available + reserved. Reservations are deducted from
	 * available and added to reserved.
	 */
	public Integer getTotalQuantity() {
		return availableQuantity + reservedQuantity;
	}
}
