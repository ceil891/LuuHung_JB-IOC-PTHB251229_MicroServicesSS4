package com.example.customer.service;

import com.example.customer.dto.CustomerRequestDTO;
import com.example.customer.dto.CustomerResponseDTO;
import com.example.customer.entity.Customer;
import com.example.customer.exception.ResourceNotFoundException;
import com.example.customer.repository.CustomerRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public CustomerResponseDTO registerCustomer(CustomerRequestDTO dto) {
        // Hash password using BCrypt
        String hashedPassword = BCrypt.hashpw(dto.getPassword(), BCrypt.gensalt());
        
        Customer customer = new Customer();
        customer.setFullName(dto.getFullName());
        customer.setEmail(dto.getEmail());
        customer.setPassword(hashedPassword);
        customer.setAddress(dto.getAddress());
        
        Customer saved = customerRepository.save(customer);
        return mapToResponseDTO(saved);
    }

    public CustomerResponseDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return mapToResponseDTO(customer);
    }

    public Optional<CustomerResponseDTO> login(String email, String password) {
        Optional<Customer> optionalCustomer = customerRepository.findByEmail(email);
        if (optionalCustomer.isPresent()) {
            Customer customer = optionalCustomer.get();
            // Check password match
            if (BCrypt.checkpw(password, customer.getPassword())) {
                return Optional.of(mapToResponseDTO(customer));
            }
        }
        return Optional.empty();
    }

    private CustomerResponseDTO mapToResponseDTO(Customer customer) {
        CustomerResponseDTO response = new CustomerResponseDTO();
        response.setId(customer.getId());
        response.setFullName(customer.getFullName());
        response.setEmail(customer.getEmail());
        response.setAddress(customer.getAddress());
        return response;
    }
}
