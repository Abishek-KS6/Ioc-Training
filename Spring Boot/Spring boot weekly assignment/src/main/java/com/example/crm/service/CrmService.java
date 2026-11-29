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
    private final AuditService auditService;

    public CrmService(CustomerRepository customerRepository,
                      InteractionRepository interactionRepository,
                      AuditService auditService) {
        this.customerRepository = customerRepository;
        this.interactionRepository = interactionRepository;
        this.auditService = auditService;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Customer> searchCustomers(String query, CustomerStatus status) {
        String normalizedQuery = query == null ? "" : query.trim();
        return customerRepository.searchCustomers(normalizedQuery, status);
    }

    public List<Customer> getCustomersForAgent(User agent) {
        return customerRepository.findByAssignedAgentOrderByCreatedAtDesc(agent);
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
        Customer saved = customerRepository.save(customer);
        auditService.log(assignedAgent.getUsername(), "CUSTOMER_CREATED",
                "Created customer '" + saved.getName() + "' (" + saved.getEmail() + ")");
        return saved;
    }

    @Transactional
    public Customer updateCustomer(Long customerId, Customer updated, String actingUsername) {
        Customer existing = getCustomerById(customerId);
        String normalizedEmail = updated.getEmail().trim().toLowerCase();
        if (customerRepository.existsByEmailAndIdNot(normalizedEmail, customerId)) {
            throw new IllegalArgumentException("Another customer with email '" + normalizedEmail + "' already exists.");
        }
        existing.setName(updated.getName().trim());
        existing.setEmail(normalizedEmail);
        existing.setPhone(updated.getPhone() == null ? null : updated.getPhone().trim());
        existing.setCompany(updated.getCompany() == null ? null : updated.getCompany().trim());
        existing.setStatus(updated.getStatus());
        Customer saved = customerRepository.save(existing);
        auditService.log(actingUsername, "CUSTOMER_UPDATED",
                "Updated customer #" + customerId + " (" + saved.getName() + ")");
        return saved;
    }

    @Transactional
    public Customer updateCustomerStatus(Long customerId, CustomerStatus status) {
        Customer customer = getCustomerById(customerId);
        customer.setStatus(status);
        return customerRepository.save(customer);
    }

    @Transactional
    public Customer reassignCustomer(Long customerId, User newAgent, String actingAdminUsername) {
        Customer customer = getCustomerById(customerId);
        customer.setAssignedAgent(newAgent);
        Customer saved = customerRepository.save(customer);
        auditService.log(actingAdminUsername, "CUSTOMER_REASSIGNED",
                "Reassigned customer #" + customerId + " to " + newAgent.getUsername());
        return saved;
    }

    @Transactional
    public void deleteCustomer(Long customerId) {
        Customer customer = getCustomerById(customerId);
        String name = customer.getName();
        interactionRepository.deleteByCustomer(customer);
        customerRepository.delete(customer);
        auditService.log("admin", "CUSTOMER_DELETED",
                "Deleted customer #" + customerId + " (" + name + ")");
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
