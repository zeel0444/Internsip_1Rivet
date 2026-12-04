package com.onerivet.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitMQConfig {

	public static final String PRODUCT_EXCHANGE = "product.exchange";
	public static final String PRODUCT_CREATED_ROUTINGKEY = "product.created";
	public static final String INVENTORY_EXCHANGE = "inventory.exchange";
	public static final String STOCK_UPDATED_QUEUE = "product.stock-updated.queue";
	public static final String STOCK_UPDATED_ROUTING_KEY = "stock.updated";
	
	@Bean
	public TopicExchange productExchange() {
		return new TopicExchange(PRODUCT_EXCHANGE);
	}
	
	@Bean
	public MessageConverter jsonMessageConverter() {
		return new JacksonJsonMessageConverter(new JsonMapper());
	}
	
	@Bean
	public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
		RabbitTemplate template = new RabbitTemplate(connectionFactory);
		template.setMessageConverter(jsonMessageConverter());
		return template;
	}
	
	@Bean
	public TopicExchange inventoryExchange() {
	    return new TopicExchange(INVENTORY_EXCHANGE);
	}

	@Bean
	public Queue stockUpdatedQueue() {
	    return QueueBuilder.durable(STOCK_UPDATED_QUEUE).build();
	}

	@Bean
	public Binding stockUpdatedBinding() {
	    return BindingBuilder
	            .bind(stockUpdatedQueue())
	            .to(inventoryExchange())
	            .with(STOCK_UPDATED_ROUTING_KEY);
	}
}
