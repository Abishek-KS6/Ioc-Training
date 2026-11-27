package com.example.crm.repository;

import com.example.crm.model.Customer;
import com.example.crm.model.Interaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InteractionRepository extends JpaRepository<Interaction, Long> {
    List<Interaction> findByCustomerOrderByCreatedAtDesc(Customer customer);
    List<Interaction> findAllByOrderByCreatedAtDesc();
    void deleteByCustomer(Customer customer);
}
