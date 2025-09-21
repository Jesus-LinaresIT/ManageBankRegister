package com.accountManagement.creative.repository;

import com.accountManagement.creative.model.Account;
import com.accountManagement.creative.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 *
 * @author Jesus_Linares
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
