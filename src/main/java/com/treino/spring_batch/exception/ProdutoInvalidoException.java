package com.treino.spring_batch.exception;

public class ProdutoInvalidoException extends RuntimeException {

    private final String linhaOriginal;

    public ProdutoInvalidoException(String motivo, String linhaOriginal) {
        super(motivo);
        this.linhaOriginal = linhaOriginal;
    }

    public String getLinhaOriginal() {
        return linhaOriginal;
    }
}
