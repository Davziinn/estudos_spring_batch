package com.treino.spring_batch.processor;

import com.treino.spring_batch.dto.ProdutoCsvDTO;
import com.treino.spring_batch.entity.ProdutoEntity;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ProdutoProcessor implements ItemProcessor<ProdutoCsvDTO, ProdutoEntity> {

    @Override
    public @Nullable ProdutoEntity process(ProdutoCsvDTO item) throws Exception {

        if (item.getNome() == null || item.getNome().isBlank()) {
            return null;
        }

        if (item.getPreco() == null || item.getPreco().isBlank()) {
            return null;
        }

        if (item.getEstoque() == null || item.getEstoque().isBlank()) {
            return null;
        }

        try {
            BigDecimal preco = new BigDecimal(item.getPreco().trim());
            Integer estoque = Integer.valueOf(item.getEstoque().trim());

            if (preco.compareTo(BigDecimal.ZERO) < 0 || estoque < 0) {
                return null;
            }

            return ProdutoEntity.builder()
                    .nome(item.getNome())
                    .preco(preco)
                    .estoque(estoque)
                    .build();
        } catch (NumberFormatException ex) {
            return null;
        }

    }
}
