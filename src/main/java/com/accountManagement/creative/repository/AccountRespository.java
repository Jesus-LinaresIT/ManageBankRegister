package com.accountManagement.creative.repository;

import com.accountManagement.creative.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface AccountRespository extends JpaRepository<Account, Long> {
    Optional<Account> findByNumeroCuenta(String numeroCuenta);
}
