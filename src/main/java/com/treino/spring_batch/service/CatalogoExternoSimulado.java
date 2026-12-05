package com.treino.spring_batch.service;

import com.treino.spring_batch.exception.ErroTemporarioException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
public class CatalogoExternoSimulado {

    private final AtomicInteger chamadas = new AtomicInteger();

    public void confirmarProduto (String nome) {
        int numeroChamadas = chamadas.incrementAndGet();

        if (numeroChamadas % 7 == 0) {
            log.warn("Catalogo Externo indisponível na chamada #{} (produto: {})", numeroChamadas, nome);

            throw new ErroTemporarioException("Catalogo Externo indisponível (chamada #) " + numeroChamadas + ")");
        }
    }
}
