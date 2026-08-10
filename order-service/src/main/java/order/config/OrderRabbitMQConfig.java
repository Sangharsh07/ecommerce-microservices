package order.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderRabbitMQConfig {

    // ---- Exchange ----
    @Bean
    public DirectExchange inventoryExchange() {
        return new DirectExchange("inventory.exchange");
    }
    
    // ---- Queue for reservation requests ----
    @Bean
    public Queue inventoryReserveQueue() {
        return QueueBuilder.durable("inventory.reserve.queue").build();
    }
    
    // ---- Binding: routes messages with key "inventory.reserve" to the queue ----
    @Bean
    public Binding reserveBinding() {
    	return BindingBuilder
    			.bind(inventoryReserveQueue())
    			.to(inventoryExchange())
    			.with("inventory.reserve"); // routing key
    }
}
