/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.accountManagement.creative.service;

import com.accountManagement.creative.dto.AccountTransactionDTO;
import com.accountManagement.creative.exception.AccountNotFoundException;
import com.accountManagement.creative.exception.InsufficientFundsException;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;


@Service
public class AccountService {
    private final JdbcTemplate jdbcTemplate;
    public AccountService(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public AccountTransactionDTO deposit(Long accountId, BigDecimal amount){

        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_abonarCuenta");

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("P_ACCOUNTID", accountId)
                .addValue("P_MONTO", amount);
        try {
            var out = call.execute(params);

            Long txnId = ((Number) out.get("P_TXN_ID")).longValue();
            BigDecimal saldo = new BigDecimal(out.get("P_NEW_SALDO").toString());

            return new AccountTransactionDTO(
                    accountId,
                    txnId,
                    amount,
                    saldo,
                    Instant.now()
            );
        }catch(DataAccessException ex){
            if (ex.getMessage() != null && ex.getMessage().contains("-20001")){
                throw new AccountNotFoundException("Cuenta no encontrada...");
            }
            throw new RuntimeException("Error al depositar...", ex);
        }
    }

    @Transactional
    public AccountTransactionDTO withdraw(Long accountId, BigDecimal amount){
        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_retirarCuenta");

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("P_ACCOUNTID", accountId)
                .addValue("P_MONTO", amount);

        try{
            var out = call.execute(params);

            Number txnNum = (Number) out.get("P_TXN_ID");
            if (txnNum == null)throw new IllegalStateException("Stored procedure no devolvio P_TXN_ID");

            Long txnId = txnNum.longValue();
            BigDecimal saldo = (BigDecimal) out.get("P_NEW_SALDO");
            if (saldo == null){
                saldo = new BigDecimal(((Number) out.get("P_NEW_SALDO")).toString());
            }

            return new AccountTransactionDTO(
                    accountId,
                    txnId,
                    amount,
                    saldo,
                    Instant.now()
            );

        }catch (DataAccessException ex) {
            if (ex.getMessage().contains("Saldo insuficiente")){
                throw new InsufficientFundsException("Saldo insuficiente");
            }
            if (ex.getMessage() != null && ex.getMessage().contains("-20001")){
                throw new AccountNotFoundException("Cuenta no encontrada...");
            }
            throw new RuntimeException("Error al retirar: " + ex.getMessage(), ex);
        }
    }

}
