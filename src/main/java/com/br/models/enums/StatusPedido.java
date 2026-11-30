package com.br.models.enums;

public enum StatusPedido {
    PENDENTE("Pendente"),
    PAGAMENTO_APROVADO("Pagamento aprovado"),
    ACEITO("Aceito"),
    EM_PREPARO("Em preparo"),
    PRONTO_SAIU_ENTREGA("Pronto/Saiu para entrega"),
    ENTREGUE("Entregue"),
    CANCELADO("Cancelado");

    private final String descricao;

    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Fluxo permitido: Pagamento aprovado -> Aceito -> Em preparo -> Pronto/Saiu -> Entregue. */
    public StatusPedido proximo() {
        return switch (this) {
            case PAGAMENTO_APROVADO -> ACEITO;
            case ACEITO -> EM_PREPARO;
            case EM_PREPARO -> PRONTO_SAIU_ENTREGA;
            case PRONTO_SAIU_ENTREGA -> ENTREGUE;
            default -> null;
        };
    }
}
