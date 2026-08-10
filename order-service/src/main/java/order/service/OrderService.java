package order.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import order.dto.OrderRequest;
import order.dto.OrderResponse;
import order.entity.Order;
import order.entity.OrderItem;
import order.event.OrderEventPublisher;
import order.mapper.OrderMapper;
import order.repository.OrderRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

	private final OrderRepository orderRepository;
	private final OrderMapper orderMapper;
	private final OrderEventPublisher eventPublisher;

	// Fetching Order By User ID
	@Transactional(readOnly = true)
	public List<OrderResponse> getOrdersByUserId(Long userId) {
		log.info("Fetching orders for user: {}", userId);
		return orderRepository.findByUserId(userId).stream().map(orderMapper::toResponse).toList();
	}

	// Fetching a Single order By Order Id
	@Transactional(readOnly = true)
	public OrderResponse getOrderById(Long orderId) {
		log.info("Fetching order with id: {}", orderId);
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
		return orderMapper.toResponse(order);
	}

	// Creating the Order
	@Transactional
	public OrderResponse createOrder(OrderRequest request) {
		log.info("Creating order for user: {}", request.getUserId());

		// Step 1: Build Order entity with items from the request
		Order order = buildOrderEntity(request);

		// Step 2: Calculate and set total amount
		BigDecimal total = order.getItems().stream().map(OrderItem::getTotalPrice).reduce(BigDecimal.ZERO,
				BigDecimal::add);
		order.setTotalAmount(total);

		// Step 3: Persist the order (status = PENDING)
		Order savedOrder = orderRepository.save(order);
		log.info("Order saved with id: {}, status: PENDING", savedOrder.getId());

		// Step 4: Publish inventory reservation command to RabbitMQ
		// The Inventory Service will consume this and respond asynchronously
		eventPublisher.publishInventoryReserveEvent(savedOrder);

		// Step 5: Publish order-created event to Kafka (for audit/analytics)
		eventPublisher.publishOrderCreatedEvent(savedOrder);

		log.info("Order events published for order id: {}", savedOrder.getId());
		return orderMapper.toResponse(savedOrder);
	}

	/**
	 * Converts the flat DTO request into the JPA entity hierarchy. Each
	 * OrderItemRequest becomes an OrderItem with calculated totalPrice.
	 */
	private Order buildOrderEntity(OrderRequest request) {
		List<OrderItem> items = request.getItems().stream()
				.map((itemReq) -> OrderItem.builder().productId(itemReq.getProductId())
						.productName(itemReq.getProductName()).productPrice(itemReq.getProductPrice())
						.totalPrice(itemReq.getProductPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())))
						.build())
				.toList();

		return Order.builder().userId(request.getUserId()).items(items).build();
	}
	
}