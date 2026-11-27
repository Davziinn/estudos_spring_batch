package com.treino.spring_batch.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "TB_PDT")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class ProdutoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PDT")
    private Long id;

    @Column(name = "NM_PDT")
    private String nome;

    @Column(name = "PR_PDT")
    private BigDecimal preco;

    @Column(name = "ES_PDT")
    private Integer estoque;
}
