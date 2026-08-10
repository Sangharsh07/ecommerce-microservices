package inventory.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventoryRabbitMQConfig {
	@Bean
	public DirectExchange inventoryExchange() {
		return new DirectExchange("inventory.exchange");
	}

	@Bean
	public Queue inventoryReserveQueue() {
		return QueueBuilder.durable("inventory.reserve.queue").build();
	}

	@Bean
	public Binding reserveBinding() {
		return BindingBuilder.bind(inventoryReserveQueue()).to(inventoryExchange()).with("inventory.reserve");
	}

	/**
	 * Configures Jackson for message deserialization. Ensures messages arrive as
	 * JSON strings, not byte arrays.
	 */
	@Bean
	public MessageConverter jsonMessageConverter() {
		return new Jackson2JsonMessageConverter();
	}
}