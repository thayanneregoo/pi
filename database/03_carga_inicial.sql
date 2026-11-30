-- =====================================================================
-- 03 - CARGA INICIAL (idempotente)
-- =====================================================================
IF NOT EXISTS (SELECT 1 FROM dbo.TB_FUNCIONARIO)
    INSERT dbo.TB_FUNCIONARIO (nome, papel) VALUES ('Ana Gestora', 'GESTOR'), ('Joao Operador', 'OPERADOR');
GO
IF NOT EXISTS (SELECT 1 FROM dbo.TB_AREA_ENTREGA)
    INSERT dbo.TB_AREA_ENTREGA (bairro, taxa_entrega, pedido_minimo) VALUES
        ('Centro', 5.00, 20.00), ('Boa Viagem', 7.00, 25.00), ('Casa Amarela', 9.00, 30.00);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.TB_CUPOM)
    INSERT dbo.TB_CUPOM (codigo, percentual, ativo) VALUES ('BEMVINDO10', 10.00, 1), ('FRETE5', 5.00, 1);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.TB_CLIENTE)
BEGIN
    INSERT dbo.TB_CLIENTE (nome, telefone, email, telefone_verificado) VALUES
        ('Maria Silva',  '81999990001', 'maria@email.com', 1),
        ('Carlos Souza', '81999990002', NULL,              1),
        ('Paula Lima',   '81999990003', NULL,              0);

    INSERT dbo.TB_ENDERECO (id_cliente, rua, numero, bairro, cep, referencia, latitude, longitude, disponivel_entrega)
    SELECT c.id_cliente, v.rua, v.numero, v.bairro, v.cep, v.ref, v.lat, v.lng,
           CASE WHEN EXISTS (SELECT 1 FROM dbo.TB_AREA_ENTREGA a WHERE a.bairro = v.bairro) THEN 1 ELSE 0 END
      FROM (VALUES
        ('81999990001', 'Av. Boa Viagem', '1000', 'Boa Viagem', '51011-000', 'Perto da praca', -8.1200000, -34.9000000),
        ('81999990002', 'Rua da Aurora',  '50',   'Centro',     '50050-000', NULL,             -8.0600000, -34.8800000),
        ('81999990003', 'Rua Distante',   '10',   'Cabo',       '54500-000', NULL,             -8.2800000, -35.0300000)
      ) v(tel, rua, numero, bairro, cep, ref, lat, lng)
      JOIN dbo.TB_CLIENTE c ON c.telefone = v.tel;
END
GO
IF NOT EXISTS (SELECT 1 FROM dbo.TB_PRODUTO)
BEGIN
    INSERT dbo.TB_PRODUTO (nome, descricao, preco, categoria, status) VALUES
        ('Pizza Calabresa', 'Molho, mussarela e calabresa', 42.00, 'Pizzas',  'ATIVO'),
        ('Pizza Margherita','Molho, mussarela e manjericao', 40.00, 'Pizzas',  'ATIVO'),
        ('Hamburguer Artesanal', 'Pao brioche, 180g e cheddar', 28.00, 'Lanches', 'ATIVO'),
        ('Refrigerante Lata', '350ml', 8.00, 'Bebidas', 'ATIVO'),
        ('Suco Natural', '500ml', 9.00, 'Bebidas', 'PAUSADO');

    INSERT dbo.TB_GRUPO_OPCAO (id_produto, nome, obrigatorio, min_selecoes, max_selecoes)
    SELECT id_produto, 'Tamanho', 1, 1, 1 FROM dbo.TB_PRODUTO WHERE categoria = 'Pizzas';
    INSERT dbo.TB_GRUPO_OPCAO (id_produto, nome, obrigatorio, min_selecoes, max_selecoes)
    SELECT id_produto, 'Adicionais', 0, 0, 2 FROM dbo.TB_PRODUTO WHERE categoria IN ('Pizzas', 'Lanches');

    INSERT dbo.TB_OPCAO (id_grupo_opcao, nome, preco_adicional)
    SELECT g.id_grupo_opcao, o.nome, o.preco
      FROM dbo.TB_GRUPO_OPCAO g
      JOIN (VALUES ('Tamanho', 'Media', 0.00), ('Tamanho', 'Grande', 10.00),
                   ('Adicionais', 'Borda recheada', 6.00), ('Adicionais', 'Bacon', 5.00)) o(grupo, nome, preco)
        ON o.grupo = g.nome;
END
GO
IF NOT EXISTS (SELECT 1 FROM dbo.TB_PEDIDO)
BEGIN
    DECLARE @cli INT = (SELECT id_cliente FROM dbo.TB_CLIENTE WHERE telefone = '81999990001');
    DECLARE @end INT = (SELECT id_endereco FROM dbo.TB_ENDERECO WHERE id_cliente = @cli);
    DECLARE @pizza INT = (SELECT id_produto FROM dbo.TB_PRODUTO WHERE nome = 'Pizza Calabresa');
    DECLARE @refri INT = (SELECT id_produto FROM dbo.TB_PRODUTO WHERE nome = 'Refrigerante Lata');
    DECLARE @func INT = (SELECT id_funcionario FROM dbo.TB_FUNCIONARIO WHERE papel = 'OPERADOR');
    DECLARE @ped INT;

    -- Pedido entregue: pizza grande (42 + 10) + 2 refrigerantes = 68 + taxa 7 = 75
    INSERT dbo.TB_PEDIDO (id_cliente, id_endereco, tipo_entrega, data_pedido, status,
                          subtotal_produtos, taxa_entrega, desconto_cupom, valor_total, version)
    VALUES (@cli, @end, 'ENTREGA', DATEADD(HOUR, -2, SYSDATETIME()), 'ENTREGUE', 68.00, 7.00, 0, 75.00, 0);
    SET @ped = SCOPE_IDENTITY();

    INSERT dbo.TB_ITEM_PEDIDO (id_pedido, id_produto, quantidade, preco_unitario, observacao)
    VALUES (@ped, @pizza, 1, 52.00, 'sem cebola'), (@ped, @refri, 2, 8.00, NULL);

    INSERT dbo.TB_ITEM_OPCAO (id_item, id_opcao)
    SELECT i.id_item, o.id_opcao
      FROM dbo.TB_ITEM_PEDIDO i, dbo.TB_OPCAO o
      JOIN dbo.TB_GRUPO_OPCAO g ON g.id_grupo_opcao = o.id_grupo_opcao
     WHERE i.id_pedido = @ped AND i.id_produto = @pizza AND g.id_produto = @pizza
       AND g.nome = 'Tamanho' AND o.nome = 'Grande';

    INSERT dbo.TB_PAGAMENTO (id_pedido, forma_pagamento, status_pagamento, valor, id_transacao_gateway)
    VALUES (@ped, 'PIX', 'APROVADO', 75.00, 'pix-seed-0001');

    INSERT dbo.TB_HISTORICO_STATUS_PEDIDO (id_pedido, status, data_alteracao, id_funcionario, motivo) VALUES
        (@ped, 'PENDENTE',            DATEADD(HOUR, -2, SYSDATETIME()), NULL, 'Pedido criado'),
        (@ped, 'PAGAMENTO_APROVADO',  DATEADD(MINUTE, -115, SYSDATETIME()), NULL, 'Pagamento aprovado'),
        (@ped, 'ACEITO',              DATEADD(MINUTE, -110, SYSDATETIME()), @func, NULL),
        (@ped, 'EM_PREPARO',          DATEADD(MINUTE, -100, SYSDATETIME()), @func, NULL),
        (@ped, 'PRONTO_SAIU_ENTREGA', DATEADD(MINUTE, -70,  SYSDATETIME()), @func, NULL),
        (@ped, 'ENTREGUE',            DATEADD(MINUTE, -40,  SYSDATETIME()), @func, NULL);

    INSERT dbo.TB_AVALIACAO (id_pedido, nota, comentario) VALUES (@ped, 5, 'Chegou quente e no prazo!');
END
GO
