package com.treino.spring_batch.processor;

import com.treino.spring_batch.dto.ProdutoCsvDTO;
import com.treino.spring_batch.entity.ProdutoEntity;
import com.treino.spring_batch.exception.ProdutoInvalidoException;
import com.treino.spring_batch.service.CatalogoExternoSimulado;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ProdutoProcessor implements ItemProcessor<ProdutoCsvDTO, ProdutoEntity> {

    private final CatalogoExternoSimulado catalogo;

    public ProdutoProcessor(CatalogoExternoSimulado catalogo) {
        this.catalogo = catalogo;
    }



    @Override
    public @Nullable ProdutoEntity process(ProdutoCsvDTO item) throws Exception {

        String linha = item.getNome()+ "," + item.getPreco() + "," + item.getEstoque();

        if (item.getNome() == null || item.getNome().isBlank()) {
            throw new ProdutoInvalidoException("nome vazio", linha);
        }

        if (item.getPreco() == null || item.getPreco().isBlank()) {
            throw new ProdutoInvalidoException("preco vazio", linha);
        }

        if (item.getEstoque() == null || item.getEstoque().isBlank()) {
            throw new ProdutoInvalidoException("estoque vazio", linha);
        }

        BigDecimal preco;
        Integer estoque;

        try {
            preco = new BigDecimal(item.getPreco().trim());
            estoque = Integer.valueOf(item.getEstoque().trim());
        } catch (NumberFormatException ex) {
            throw new ProdutoInvalidoException("preco ou estoque nao numerico", linha);
        }

        if (preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new ProdutoInvalidoException("preco negativo", linha);
        }

        if (estoque < 0) {
            throw new ProdutoInvalidoException("estoque negativo", linha);
        }

        catalogo.confirmarProduto(item.getNome().trim());

        return ProdutoEntity.builder()
                .nome(item.getNome())
                .preco(preco)
                .estoque(estoque)
                .build();

    }
}
