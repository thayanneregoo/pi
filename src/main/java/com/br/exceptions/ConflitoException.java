package com.br.exceptions;

/** Conflito (ex.: conta duplicada) -> HTTP 409. */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String message) {
        super(message);
    }
}
