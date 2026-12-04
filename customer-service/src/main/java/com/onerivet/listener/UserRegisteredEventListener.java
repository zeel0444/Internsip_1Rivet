package com.onerivet.listener;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.onerivet.entity.Customer;
import com.onerivet.event.UserRegisteredEvent;
import com.onerivet.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserRegisteredEventListener {

    private final CustomerRepository customerRepo;

    @RabbitListener(queues = "customer.user-registered.queue")
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("Received UserRegisteredEvent: {}", event);
        if (customerRepo.existsByEmail(event.email())) {
            log.warn("Customer already exists with email: {}", event.email());
            return;
        }

        Customer customer = Customer.builder()
                .id(event.userId())
                .email(event.email())
                .firstName(event.firstName())
                .lastName(event.lastName())
                .phoneNumber(event.phone())
                .build();
        customerRepo.save(customer);
        log.info("Customer persisted with id: {}", event.userId());
    }
}
