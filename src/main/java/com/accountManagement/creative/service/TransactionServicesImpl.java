package com.accountManagement.creative.service;

import com.accountManagement.creative.dto.TransactionDTO;
import com.accountManagement.creative.model.Transaction;
import com.accountManagement.creative.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionServicesImpl implements TransactionService {
    private final TransactionRepository transactionRepository;

    public TransactionServicesImpl(TransactionRepository transactionRepository){
        this.transactionRepository = transactionRepository;
    }

    @Override
    public List<TransactionDTO> getByAccountId(Long accountId){
        List<Transaction> transactions = transactionRepository
                .findByAccountIdOrderByFechaHoraDesc(accountId);

        return transactions.stream()
                .map(item -> new TransactionDTO(
                        item.getId(),
                        item.getMonto(),
                        item.getTipo().name(),
                        item.getFechaHora()
                ))
                .collect(Collectors.toList());
    }
}
