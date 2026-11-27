package com.example.crm.service;

import com.example.crm.model.Customer;
import com.example.crm.model.CustomerStatus;
import com.example.crm.model.Interaction;
import com.example.crm.model.InteractionType;
import com.example.crm.model.User;
import com.example.crm.repository.CustomerRepository;
import com.example.crm.repository.InteractionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CrmService {

    private final CustomerRepository customerRepository;
    private final InteractionRepository interactionRepository;

    public CrmService(CustomerRepository customerRepository, InteractionRepository interactionRepository) {
        this.customerRepository = customerRepository;
        this.interactionRepository = interactionRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAllByOrderByCreatedAtDesc();
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found."));
    }

    public long countByStatus(CustomerStatus status) {
        return customerRepository.countByStatus(status);
    }

    @Transactional
    public Customer createCustomer(Customer customer, User assignedAgent) {
        String normalizedEmail = customer.getEmail().trim().toLowerCase();
        if (customerRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("A customer with email '" + normalizedEmail + "' already exists.");
        }
        customer.setEmail(normalizedEmail);
        customer.setAssignedAgent(assignedAgent);
        return customerRepository.save(customer);
    }

    @Transactional
    public Customer updateCustomerStatus(Long customerId, CustomerStatus status) {
        Customer customer = getCustomerById(customerId);
        customer.setStatus(status);
        return customerRepository.save(customer);
    }

    @Transactional
    public void deleteCustomer(Long customerId) {
        Customer customer = getCustomerById(customerId);
        interactionRepository.deleteByCustomer(customer);
        customerRepository.delete(customer);
    }

    public List<Interaction> getInteractionsForCustomer(Customer customer) {
        return interactionRepository.findByCustomerOrderByCreatedAtDesc(customer);
    }

    public List<Interaction> getAllInteractions() {
        return interactionRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public Interaction logInteraction(Long customerId, User agent, InteractionType type, String notes) {
        Customer customer = getCustomerById(customerId);
        Interaction interaction = new Interaction(customer, agent, type, notes.trim());
        return interactionRepository.save(interaction);
    }
}
