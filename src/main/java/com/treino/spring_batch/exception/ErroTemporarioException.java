package com.treino.spring_batch.exception;

public class ErroTemporarioException extends RuntimeException {
    public ErroTemporarioException(String message) {
        super(message);
    }
}
