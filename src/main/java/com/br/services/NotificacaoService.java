package com.br.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Simula o envio de push/WhatsApp. Em produção seria trocado por uma integração real. */
@Service
public class NotificacaoService {
    private static final Logger log = LoggerFactory.getLogger(NotificacaoService.class);

    public void notificarCliente(String telefone, String mensagem) {
        log.info("[NOTIFICAÇÃO -> {}] {}", telefone, mensagem);
    }

    public void alertarOperador(String mensagem) {
        log.warn("[ALERTA OPERADOR] {}", mensagem);
    }
}
