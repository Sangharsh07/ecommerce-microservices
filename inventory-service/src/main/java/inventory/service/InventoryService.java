package inventory.service;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import common.exception.BusinessException;
import common.exception.ResourceNotFoundException;
import inventory.entity.Inventory;
import inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {
	private final InventoryRepository inventoryRepository;

	/**
	 * Reserves stock for a specific product. Uses optimistic locking to prevent
	 * overselling under concurrent requests.
	 *
	 * @param productId The product to reserve stock for
	 * @param quantity  The quantity to reserve
	 * @param orderId   The order ID (for logging and potential rollback)
	 * @throws BusinessException if insufficient stock or optimistic lock failure
	 */
	@Transactional
	public void reserveStock(Long productId, Integer quantity, Long orderId) {
		log.info("Reserving {} units of product {} for order {}", quantity, productId, orderId);

		Inventory inventory = inventoryRepository.findByProductId(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));

		if (inventory.getAvailableQuantity() < quantity) {
			log.warn("Insufficient stock for product {}. Requested: {}, Available: {}", productId, quantity,
					inventory.getAvailableQuantity());
			throw new BusinessException(String.format("Insufficient stock for product %d. Requested: %d, Available: %d",
					productId, quantity, inventory.getAvailableQuantity()));
		}

		// Deduct From available and add to reserved

		inventory.setAvailableQuantity(inventory.getAvailableQuantity() - quantity);

		inventory.setReservedQuantity(inventory.getReservedQuantity() + quantity);

		try {
			inventoryRepository.save(inventory);
			log.info("Stock reserved: {} units of product {} for order {}. Version: {}", quantity, productId, orderId,
					inventory.getVersion());
		} catch (ObjectOptimisticLockingFailureException ex) {
			// Another request modified this inventory record concurrently
			log.warn("Optimistic lock failure for product {} on order {}. Retrying...", productId, orderId);
			throw new BusinessException("Concurrent stock update detected. Please retry the order.");
		}
	}

	/**
	 * Releases reserved stock (used when an order is cancelled).
	 */
	@Transactional
	public void releaseStock(Long productId, Integer quantity, Long orderId) {
		log.info("Releasing {} units of product {} from order {}", quantity, productId, orderId);

		Inventory inventory = inventoryRepository.findByProductId(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));

		inventory.setReservedQuantity(inventory.getReservedQuantity() - quantity);

		inventory.setAvailableQuantity(inventory.getAvailableQuantity() + quantity);

		inventoryRepository.save(inventory);
		log.info("Stock released: {} units of product {} from order {}", quantity, productId, orderId);
	}

	/**
	 * Confirms reservation: moves stock from reserved to permanently deducted.
	 * Called when order status changes from PENDING to CONFIRMED.
	 */
	@Transactional
	public void confirmReservation(Long productId, Integer quantity, Long orderId) {
		log.info("Confirming reservation: {} units of product {} for order {}", quantity, productId, orderId);

		Inventory inventory = inventoryRepository.findByProductId(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));

		inventory.setReservedQuantity(inventory.getReservedQuantity() - quantity);
		// availableQuantity stays the same — stock is permanently deducted

		inventoryRepository.save(inventory);
		log.info("Reservation confirmed for order {}", orderId);
	}

	@Transactional(readOnly = true)
	public Inventory getInventoryByProductId(Long productId) {
		return inventoryRepository.findByProductId(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));
	}
}
