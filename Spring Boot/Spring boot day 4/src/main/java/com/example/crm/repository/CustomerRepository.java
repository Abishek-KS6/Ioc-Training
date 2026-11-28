package com.example.crm.repository;

import com.example.crm.model.Customer;
import com.example.crm.model.CustomerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findAllByOrderByCreatedAtDesc();
    boolean existsByEmail(String email);
    long countByStatus(CustomerStatus status);
}
