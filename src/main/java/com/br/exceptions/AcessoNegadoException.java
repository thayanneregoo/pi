package com.br.exceptions;

/** Papel sem permissão para a ação -> HTTP 403. */
public class AcessoNegadoException extends RuntimeException {
    public AcessoNegadoException(String message) {
        super(message);
    }
}
