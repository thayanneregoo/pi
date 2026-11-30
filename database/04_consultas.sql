-- =====================================================================
-- 04 - CONSULTAS SIMPLES E COMPLEXAS (funcoes de agregacao)
-- =====================================================================

-- 1) Simples: cardapio ativo por categoria
SELECT categoria, nome, preco FROM dbo.TB_PRODUTO WHERE status = 'ATIVO' ORDER BY categoria, nome;

-- 2) Agregacao: quantidade de produtos e preco medio/min/max por categoria
SELECT categoria, COUNT(*) AS qtd, AVG(preco) AS preco_medio, MIN(preco) AS menor, MAX(preco) AS maior
  FROM dbo.TB_PRODUTO GROUP BY categoria;

-- 3) Agregacao + HAVING: categorias com mais de um produto
SELECT categoria, COUNT(*) AS qtd FROM dbo.TB_PRODUTO GROUP BY categoria HAVING COUNT(*) > 1;

-- 4) JOIN + agregacao: faturamento e quantidade de pedidos por status
SELECT status, COUNT(*) AS qtd_pedidos, SUM(valor_total) AS faturamento
  FROM dbo.TB_PEDIDO GROUP BY status;

-- 5) JOIN multiplo: produtos mais vendidos (exclui cancelados)
SELECT pr.nome, SUM(i.quantidade) AS qtd_vendida, SUM(i.quantidade * i.preco_unitario) AS receita
  FROM dbo.TB_ITEM_PEDIDO i
  JOIN dbo.TB_PEDIDO p   ON p.id_pedido = i.id_pedido
  JOIN dbo.TB_PRODUTO pr ON pr.id_produto = i.id_produto
 WHERE p.status <> 'CANCELADO'
 GROUP BY pr.nome
 ORDER BY qtd_vendida DESC;

-- 6) Complexa: ranking de clientes por gasto total e ticket medio
SELECT c.nome, COUNT(p.id_pedido) AS pedidos, SUM(p.valor_total) AS gasto_total, AVG(p.valor_total) AS ticket_medio
  FROM dbo.TB_CLIENTE c
  JOIN dbo.TB_PEDIDO p ON p.id_cliente = c.id_cliente AND p.status = 'ENTREGUE'
 GROUP BY c.nome
 ORDER BY gasto_total DESC;

-- 7) Complexa: nota media e total de avaliacoes (LEFT JOIN: inclui produtos/pedidos sem nota)
SELECT AVG(CAST(nota AS DECIMAL(3,2))) AS nota_media, COUNT(*) AS total_avaliacoes FROM dbo.TB_AVALIACAO;

-- 8) Subconsulta: pedidos acima do valor medio
SELECT id_pedido, valor_total FROM dbo.TB_PEDIDO
 WHERE valor_total > (SELECT AVG(valor_total) FROM dbo.TB_PEDIDO);

-- 9) Complexa: clientes sem nenhum pedido
SELECT c.nome FROM dbo.TB_CLIENTE c LEFT JOIN dbo.TB_PEDIDO p ON p.id_cliente = c.id_cliente WHERE p.id_pedido IS NULL;

-- 10) Complexa: tempo medio (minutos) entre "Em preparo" e "Pronto/Saiu para entrega" - base do SLA
SELECT AVG(DATEDIFF(MINUTE, a.data_alteracao, b.data_alteracao)) AS minutos_medios_preparo
  FROM dbo.TB_HISTORICO_STATUS_PEDIDO a
  JOIN dbo.TB_HISTORICO_STATUS_PEDIDO b ON b.id_pedido = a.id_pedido
 WHERE a.status = 'EM_PREPARO' AND b.status = 'PRONTO_SAIU_ENTREGA';

-- 11) Uso das rotinas
-- EXEC dbo.sp_resumo_pedido 1;
-- EXEC dbo.sp_relatorio_vendas '2000-01-01', '2100-01-01';
-- EXEC dbo.sp_expirar_pix_pendentes 15;
-- SELECT dbo.fn_taxa_entrega_bairro('Centro'), dbo.fn_valor_total_pedido(1);
-- SELECT * FROM dbo.TB_AUDITORIA;
