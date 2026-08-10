package inventory.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import common.event.InventoryReservationEvent;
import common.event.OrderCreatedEvent;
import inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Consumes inventory-related events from RabbitMQ. Full queue/exchange
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventConsumer {
    private final InventoryService inventoryService;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
	/**
     * Listens on inventory.reserve.queue for order creation events.
     * Processes each item: reserves stock or reports failure.
     */
    @RabbitListener(queues = "inventory.reserve.queue")
    public void handleReserveEvent(String messageJson) {
    	 try {
             log.info("Received reservation event: {}", messageJson);

             // Deserialize JSON to OrderCreatedEvent
             OrderCreatedEvent event = objectMapper.readValue(
                     messageJson, OrderCreatedEvent.class);

             boolean allReserved = true;
             String failureReason = null;
             
          // Reserve stock for each order item
             for(OrderCreatedEvent.OrderItemsEvent item : event.getItems()) {
                 try {
                     inventoryService.reserveStock(
                             item.getProductId(),
                             item.getQuantity(),
                             event.getOrderId());
                 } catch (Exception e) {
                     log.error("Failed to reserve product {} for order {}: {}",
                             item.getProductId(), event.getOrderId(),
                             e.getMessage());
                     allReserved = false;
                     failureReason = e.getMessage();
                     break;  // Stop processing on first failure
                 }
             }
             
             InventoryReservationEvent result = InventoryReservationEvent.builder()
                     .orderId(event.getOrderId())
                     .productId(event.getItems().get(0).getProductId())
                     .quantity(event.getItems().stream()
                             .mapToInt(OrderCreatedEvent.OrderItemsEvent::getQuantity)
                             .sum())
                     .success(allReserved)
                     .reason(failureReason)
                     .build();

             String resultJson = objectMapper.writeValueAsString(result);

             rabbitTemplate.convertAndSend(
                     "order.exchange",           // Exchange for order updates
                     "order.inventory.reserved",  // Routing key
                     resultJson);

             log.info("Published reservation result for order {}: success={}",
                     event.getOrderId(), allReserved);

         } catch (Exception e) {
             log.error("Error processing reservation event: {}", messageJson, e);
             // In production: send to a Dead Letter Queue (DLQ) for manual review
         }
     }
 }

