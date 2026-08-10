package order.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;            // Product ID (reference, not a FK to product_db)

    private String productName;        // Snapshot: product name at time of order
    private BigDecimal productPrice;   // Snapshot: price at time of order
    private Integer quantity;          // Quantity ordered

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;     // productPrice * quantity
}