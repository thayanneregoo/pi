-- =====================================================================
-- 02 - ROTINAS DE AUTOMACAO: FUNCOES, STORED PROCEDURES E TRIGGERS
-- (mensagens sem acentos para compatibilidade com o sqlcmd)
-- =====================================================================

-- FUNCAO: subtotal dos itens de um pedido
CREATE OR ALTER FUNCTION dbo.fn_subtotal_pedido (@id_pedido INT)
RETURNS NUMERIC(10,2)
AS
BEGIN
    RETURN (SELECT ISNULL(SUM(preco_unitario * quantidade), 0)
              FROM dbo.TB_ITEM_PEDIDO WHERE id_pedido = @id_pedido);
END;
GO

-- FUNCAO: taxa de entrega de um bairro (NULL = fora da area de cobertura)
CREATE OR ALTER FUNCTION dbo.fn_taxa_entrega_bairro (@bairro VARCHAR(100))
RETURNS NUMERIC(10,2)
AS
BEGIN
    RETURN (SELECT taxa_entrega FROM dbo.TB_AREA_ENTREGA WHERE bairro = @bairro);
END;
GO

-- FUNCAO: valor total = subtotal + taxa - desconto do cupom (Estoria 7)
CREATE OR ALTER FUNCTION dbo.fn_valor_total_pedido (@id_pedido INT)
RETURNS NUMERIC(10,2)
AS
BEGIN
    DECLARE @sub NUMERIC(10,2) = dbo.fn_subtotal_pedido(@id_pedido);
    RETURN (SELECT @sub + p.taxa_entrega
                  - ROUND(@sub * ISNULL(c.percentual, 0) / 100, 2)
              FROM dbo.TB_PEDIDO p
              LEFT JOIN dbo.TB_CUPOM c ON c.id_cupom = p.id_cupom AND c.ativo = 1
             WHERE p.id_pedido = @id_pedido);
END;
GO

-- PROCEDURE: resumo completo do pedido (cabecalho + itens)
CREATE OR ALTER PROCEDURE dbo.sp_resumo_pedido @id_pedido INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT p.id_pedido, c.nome AS cliente, p.tipo_entrega, p.status, p.data_pedido,
           dbo.fn_subtotal_pedido(p.id_pedido) AS subtotal_calculado,
           p.taxa_entrega, p.desconto_cupom, p.valor_total,
           dbo.fn_valor_total_pedido(p.id_pedido) AS total_calculado
      FROM dbo.TB_PEDIDO p JOIN dbo.TB_CLIENTE c ON c.id_cliente = p.id_cliente
     WHERE p.id_pedido = @id_pedido;

    SELECT pr.nome AS produto, i.quantidade, i.preco_unitario,
           i.quantidade * i.preco_unitario AS subtotal, i.observacao
      FROM dbo.TB_ITEM_PEDIDO i JOIN dbo.TB_PRODUTO pr ON pr.id_produto = i.id_produto
     WHERE i.id_pedido = @id_pedido;
END;
GO

-- PROCEDURE: relatorio de vendas por dia (agregacoes)
CREATE OR ALTER PROCEDURE dbo.sp_relatorio_vendas
    @inicio DATE, @fim DATE
AS
BEGIN
    SET NOCOUNT ON;
    SELECT CAST(data_pedido AS DATE) AS dia,
           COUNT(*)         AS qtd_pedidos,
           SUM(valor_total) AS faturamento,
           AVG(valor_total) AS ticket_medio,
           MAX(valor_total) AS maior_pedido
      FROM dbo.TB_PEDIDO
     WHERE status <> 'CANCELADO'
       AND data_pedido >= @inicio AND data_pedido < DATEADD(DAY, 1, @fim)
     GROUP BY CAST(data_pedido AS DATE)
     ORDER BY dia;
END;
GO

-- PROCEDURE: cancela pedidos com Pix pendente ha mais de N minutos (Estoria 8)
CREATE OR ALTER PROCEDURE dbo.sp_expirar_pix_pendentes @minutos INT = 15
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    DECLARE @limite DATETIME2 = DATEADD(MINUTE, -@minutos, SYSDATETIME());
    DECLARE @afetados TABLE (id_pedido INT);

    BEGIN TRANSACTION;
        UPDATE dbo.TB_PAGAMENTO
           SET status_pagamento = 'RECUSADO'
        OUTPUT inserted.id_pedido INTO @afetados (id_pedido)
         WHERE forma_pagamento = 'PIX' AND status_pagamento = 'AGUARDANDO' AND data_criacao < @limite;

        INSERT dbo.TB_HISTORICO_STATUS_PEDIDO (id_pedido, status, motivo)
        SELECT DISTINCT p.id_pedido, 'CANCELADO', 'Pix nao pago no prazo'
          FROM dbo.TB_PEDIDO p JOIN @afetados a ON a.id_pedido = p.id_pedido
         WHERE p.status = 'PENDENTE';

        UPDATE dbo.TB_PEDIDO SET status = 'CANCELADO'
         WHERE status = 'PENDENTE' AND id_pedido IN (SELECT id_pedido FROM @afetados);
    COMMIT TRANSACTION;

    SELECT COUNT(DISTINCT id_pedido) AS pedidos_afetados FROM @afetados;
END;
GO

-- TRIGGER: pedido ENTREGUE ou CANCELADO e imutavel quanto ao status
CREATE OR ALTER TRIGGER dbo.trg_pedido_status_final
ON dbo.TB_PEDIDO
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (SELECT 1 FROM inserted i JOIN deleted d ON d.id_pedido = i.id_pedido
                WHERE d.status IN ('ENTREGUE', 'CANCELADO') AND i.status <> d.status)
    BEGIN
        RAISERROR('Pedido entregue ou cancelado nao pode mudar de status.', 16, 1);
        ROLLBACK TRANSACTION;
    END
END;
GO

-- TRIGGER: avaliacao somente para pedido ENTREGUE (Estoria 10)
CREATE OR ALTER TRIGGER dbo.trg_avaliacao_somente_entregue
ON dbo.TB_AVALIACAO
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (SELECT 1 FROM inserted i JOIN dbo.TB_PEDIDO p ON p.id_pedido = i.id_pedido
                WHERE p.status <> 'ENTREGUE')
    BEGIN
        RAISERROR('Somente pedidos entregues podem ser avaliados.', 16, 1);
        ROLLBACK TRANSACTION;
    END
END;
GO

-- TRIGGER: auditoria de alteracao de preco/status de produto feita direto no banco
CREATE OR ALTER TRIGGER dbo.trg_produto_auditoria
ON dbo.TB_PRODUTO
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    INSERT dbo.TB_AUDITORIA (tabela, operacao, registro_id, descricao)
    SELECT 'TB_PRODUTO', 'UPDATE', i.id_produto,
           CONCAT('preco ', d.preco, ' -> ', i.preco, ' | status ', d.status, ' -> ', i.status)
      FROM inserted i JOIN deleted d ON d.id_produto = i.id_produto
     WHERE i.preco <> d.preco OR i.status <> d.status;
END;
GO
