package com.accountManagement.creative.service;

import com.accountManagement.creative.dto.TransactionDTO;

import java.util.List;

public interface TransactionService {
    List<TransactionDTO> getByAccountId(Long accountId);
}
