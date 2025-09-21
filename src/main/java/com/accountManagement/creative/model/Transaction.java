package com.accountManagement.creative.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "transactions")
@NoArgsConstructor
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "transaction_seq")
    @SequenceGenerator(name = "transaction_seq", sequenceName = "transaction_seq", allocationSize = 1)
    private Long id;

    @NotBlank
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @Column(precision = 19, scale = 2)
    private BigDecimal monto;

    @NotBlank
    @Enumerated(EnumType.STRING)
    private TransactionType tipo;

    @NotBlank
    @Column(name = "fecha_hora")
    private LocalDateTime fechaHora;
}
