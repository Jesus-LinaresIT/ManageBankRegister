/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.accountManagement.creative.controller;

import com.accountManagement.creative.dto.AmountDTO;

import com.accountManagement.creative.dto.ApiResponse;
import com.accountManagement.creative.dto.AccountTransactionDTO;
import com.accountManagement.creative.dto.TransactionDTO;
import com.accountManagement.creative.service.AccountService;
import com.accountManagement.creative.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {
    private final AccountService accountService;
    private final TransactionService transactionService;
    
    public AccountController(AccountService accountService, TransactionService transactionService){
        this.accountService = accountService;
        this.transactionService = transactionService;
    }
    
    @PostMapping("/{id}/deposit")
    public ResponseEntity<ApiResponse<AccountTransactionDTO>> deposit(@PathVariable Long id, @Valid @RequestBody AmountDTO dto){
        var result = accountService.deposit(id, dto.getAmount());

        var body = ApiResponse.ok(
                "Deposito aplicado correctamente",
                result
        );
        return ResponseEntity.ok().eTag(result.transactionId().toString())
                .body(body);
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<ApiResponse<AccountTransactionDTO>> withdraw(@PathVariable Long id, @Valid @RequestBody AmountDTO dto){
        var result = accountService.withdraw(id, dto.getAmount());

        var body = ApiResponse.ok(
                "Retiro aplicado correctamente",
                result
        );
        return ResponseEntity.ok().eTag(result.transactionId().toString())
                .body(body);
    }
    
    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<TransactionDTO>> transactions(@PathVariable Long id) {
        List<TransactionDTO> list = transactionService.getByAccountId(id);
        return ResponseEntity.ok(list);
    }
    

    
}
