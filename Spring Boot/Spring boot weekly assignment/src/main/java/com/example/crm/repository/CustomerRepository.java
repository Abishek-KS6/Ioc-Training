package com.example.crm.repository;

import com.example.crm.model.Customer;
import com.example.crm.model.CustomerStatus;
import com.example.crm.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findAllByOrderByCreatedAtDesc();
    List<Customer> findByAssignedAgentOrderByCreatedAtDesc(User assignedAgent);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    long countByStatus(CustomerStatus status);

    @Query("""
            SELECT c FROM Customer c
            WHERE (:status IS NULL OR c.status = :status)
              AND (:query IS NULL OR :query = ''
                   OR LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(c.email) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(COALESCE(c.company, '')) LIKE LOWER(CONCAT('%', :query, '%')))
            ORDER BY c.createdAt DESC
            """)
    List<Customer> searchCustomers(@Param("query") String query, @Param("status") CustomerStatus status);
}
