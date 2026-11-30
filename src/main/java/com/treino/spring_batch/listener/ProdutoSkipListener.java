package com.treino.spring_batch.listener;

import com.treino.spring_batch.dto.ProdutoCsvDTO;
import com.treino.spring_batch.entity.ProdutoEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.stereotype.Component;

@Component
public class ProdutoSkipListener implements SkipListener<ProdutoCsvDTO, ProdutoEntity> {

    private static final Logger log = LoggerFactory.getLogger(ProdutoSkipListener.class);

    @Override
    public void onSkipInProcess (ProdutoCsvDTO item, Throwable t) {
        log.warn("Linha PULADA no processor: [{},{},{}] motivo: {}", item.getNome(), item.getPreco(), item.getEstoque(), t.getMessage());
    }
}
