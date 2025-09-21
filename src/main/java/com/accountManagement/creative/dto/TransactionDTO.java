package com.accountManagement.creative.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {
    private Long id;
    private BigDecimal monto;
    private String tipo;
    private LocalDateTime fechaHora;
}
