package com.onerivet.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.onerivet.dto.CustomerRequestDto;
import com.onerivet.dto.CustomerResponseDto;
import com.onerivet.entity.Customer;
import com.onerivet.exception.DuplicateResourceException;
import com.onerivet.exception.ResourceNotFoundException;
import com.onerivet.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public CustomerResponseDto getMyProfile(UUID customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
        return mapToResponseDto(customer);
    }

    @Transactional
    public CustomerResponseDto updateCustomer(UUID id, CustomerRequestDto requestDto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        String targetEmail = requestDto.getEmail().trim().toLowerCase();
        if (customerRepository.existsByEmailAndIdNot(targetEmail, id)) {
            throw new DuplicateResourceException("Customer with email '" + requestDto.getEmail() + "' already exists");
        }
        customer.setFirstName(requestDto.getFirstName().trim());
        customer.setLastName(requestDto.getLastName().trim());
        customer.setEmail(targetEmail);
        customer.setPhoneNumber(requestDto.getPhoneNumber() != null ? requestDto.getPhoneNumber().trim() : null);
        return mapToResponseDto(customerRepository.save(customer));
    }

    @Transactional
    public void deleteCustomer(UUID id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }

    private CustomerResponseDto mapToResponseDto(Customer customer) {
        return CustomerResponseDto.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}
