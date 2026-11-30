-- =====================================================================
-- 01 - MODELO FISICO DeliveryFacil (idempotente; compativel com o JPA)
-- SGBD: Microsoft SQL Server 2022
-- =====================================================================
IF OBJECT_ID('dbo.TB_CLIENTE') IS NULL
CREATE TABLE dbo.TB_CLIENTE (
    id_cliente          INT IDENTITY(1,1) NOT NULL,
    nome                VARCHAR(100) NOT NULL,
    telefone            VARCHAR(15)  NOT NULL,
    email               VARCHAR(150) NULL,
    telefone_verificado BIT          NOT NULL CONSTRAINT DF_cliente_verif DEFAULT 0,
    CONSTRAINT PK_TB_CLIENTE PRIMARY KEY (id_cliente),
    CONSTRAINT UQ_TB_CLIENTE_TEL UNIQUE (telefone),
    CONSTRAINT CK_CLIENTE_EMAIL CHECK (email IS NULL OR email LIKE '%@%')
);
GO
IF OBJECT_ID('dbo.TB_FUNCIONARIO') IS NULL
CREATE TABLE dbo.TB_FUNCIONARIO (
    id_funcionario INT IDENTITY(1,1) NOT NULL,
    nome           VARCHAR(100) NOT NULL,
    papel          VARCHAR(20)  NOT NULL,
    CONSTRAINT PK_TB_FUNCIONARIO PRIMARY KEY (id_funcionario),
    CONSTRAINT CK_FUNC_PAPEL CHECK (papel IN ('OPERADOR','GESTOR'))
);
GO
IF OBJECT_ID('dbo.TB_AREA_ENTREGA') IS NULL
CREATE TABLE dbo.TB_AREA_ENTREGA (
    id_area       INT IDENTITY(1,1) NOT NULL,
    bairro        VARCHAR(100)  NOT NULL,
    taxa_entrega  NUMERIC(10,2) NOT NULL,
    pedido_minimo NUMERIC(10,2) NOT NULL CONSTRAINT DF_area_min DEFAULT 0,
    CONSTRAINT PK_TB_AREA_ENTREGA PRIMARY KEY (id_area),
    CONSTRAINT UQ_AREA_BAIRRO UNIQUE (bairro),
    CONSTRAINT CK_AREA_TAXA CHECK (taxa_entrega >= 0 AND pedido_minimo >= 0)
);
GO
IF OBJECT_ID('dbo.TB_ENDERECO') IS NULL
CREATE TABLE dbo.TB_ENDERECO (
    id_endereco        INT IDENTITY(1,1) NOT NULL,
    id_cliente         INT           NOT NULL,
    rua                VARCHAR(150)  NOT NULL,
    numero             VARCHAR(10)   NOT NULL,
    complemento        VARCHAR(100)  NULL,
    bairro             VARCHAR(100)  NOT NULL,
    cep                VARCHAR(9)    NOT NULL,
    referencia         VARCHAR(150)  NULL,
    latitude           NUMERIC(10,7) NOT NULL,
    longitude          NUMERIC(10,7) NOT NULL,
    disponivel_entrega BIT           NOT NULL CONSTRAINT DF_end_disp DEFAULT 0,
    CONSTRAINT PK_TB_ENDERECO PRIMARY KEY (id_endereco),
    CONSTRAINT FK_END_CLIENTE FOREIGN KEY (id_cliente) REFERENCES dbo.TB_CLIENTE (id_cliente),
    CONSTRAINT CK_END_CEP CHECK (cep LIKE '[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]'
                              OR cep LIKE '[0-9][0-9][0-9][0-9][0-9]-[0-9][0-9][0-9]')
);
GO
IF OBJECT_ID('dbo.TB_PRODUTO') IS NULL
CREATE TABLE dbo.TB_PRODUTO (
    id_produto INT IDENTITY(1,1) NOT NULL,
    nome       VARCHAR(100)  NOT NULL,
    descricao  VARCHAR(MAX)  NULL,
    preco      NUMERIC(10,2) NOT NULL,
    categoria  VARCHAR(50)   NOT NULL,
    foto_url   VARCHAR(255)  NULL,
    status     VARCHAR(20)   NOT NULL CONSTRAINT DF_prod_status DEFAULT 'ATIVO',
    CONSTRAINT PK_TB_PRODUTO PRIMARY KEY (id_produto),
    CONSTRAINT CK_PROD_PRECO CHECK (preco > 0),
    CONSTRAINT CK_PROD_STATUS CHECK (status IN ('ATIVO','PAUSADO'))
);
GO
IF OBJECT_ID('dbo.TB_HISTORICO_PRODUTO') IS NULL
CREATE TABLE dbo.TB_HISTORICO_PRODUTO (
    id             INT IDENTITY(1,1) NOT NULL,
    id_produto     INT          NOT NULL,
    id_funcionario INT          NOT NULL,
    campo          VARCHAR(20)  NOT NULL,
    valor_anterior VARCHAR(100) NULL,
    valor_novo     VARCHAR(100) NULL,
    data_hora      DATETIME2    NOT NULL CONSTRAINT DF_hp_data DEFAULT SYSDATETIME(),
    CONSTRAINT PK_TB_HISTORICO_PRODUTO PRIMARY KEY (id),
    CONSTRAINT FK_HP_PRODUTO FOREIGN KEY (id_produto) REFERENCES dbo.TB_PRODUTO (id_produto),
    CONSTRAINT FK_HP_FUNC FOREIGN KEY (id_funcionario) REFERENCES dbo.TB_FUNCIONARIO (id_funcionario)
);
GO
IF OBJECT_ID('dbo.TB_GRUPO_OPCAO') IS NULL
CREATE TABLE dbo.TB_GRUPO_OPCAO (
    id_grupo_opcao INT IDENTITY(1,1) NOT NULL,
    id_produto     INT         NOT NULL,
    nome           VARCHAR(50) NOT NULL,
    obrigatorio    BIT         NOT NULL,
    min_selecoes   INT         NOT NULL,
    max_selecoes   INT         NOT NULL,
    CONSTRAINT PK_TB_GRUPO_OPCAO PRIMARY KEY (id_grupo_opcao),
    CONSTRAINT FK_GRUPO_PRODUTO FOREIGN KEY (id_produto) REFERENCES dbo.TB_PRODUTO (id_produto),
    CONSTRAINT CK_GRUPO_MINMAX CHECK (min_selecoes >= 0 AND min_selecoes <= max_selecoes)
);
GO
IF OBJECT_ID('dbo.TB_OPCAO') IS NULL
CREATE TABLE dbo.TB_OPCAO (
    id_opcao        INT IDENTITY(1,1) NOT NULL,
    id_grupo_opcao  INT           NOT NULL,
    nome            VARCHAR(50)   NOT NULL,
    preco_adicional NUMERIC(10,2) NOT NULL CONSTRAINT DF_opcao_preco DEFAULT 0,
    CONSTRAINT PK_TB_OPCAO PRIMARY KEY (id_opcao),
    CONSTRAINT FK_OPCAO_GRUPO FOREIGN KEY (id_grupo_opcao) REFERENCES dbo.TB_GRUPO_OPCAO (id_grupo_opcao),
    CONSTRAINT CK_OPCAO_PRECO CHECK (preco_adicional >= 0)
);
GO
IF OBJECT_ID('dbo.TB_CUPOM') IS NULL
CREATE TABLE dbo.TB_CUPOM (
    id_cupom   INT IDENTITY(1,1) NOT NULL,
    codigo     VARCHAR(30)  NOT NULL,
    percentual NUMERIC(5,2) NOT NULL,
    ativo      BIT          NOT NULL CONSTRAINT DF_cupom_ativo DEFAULT 1,
    CONSTRAINT PK_TB_CUPOM PRIMARY KEY (id_cupom),
    CONSTRAINT UQ_CUPOM_CODIGO UNIQUE (codigo),
    CONSTRAINT CK_CUPOM_PERC CHECK (percentual > 0 AND percentual <= 100)
);
GO
IF OBJECT_ID('dbo.TB_PEDIDO') IS NULL
CREATE TABLE dbo.TB_PEDIDO (
    id_pedido         INT IDENTITY(1,1) NOT NULL,
    id_cliente        INT           NOT NULL,
    id_endereco       INT           NULL,
    id_cupom          INT           NULL,
    tipo_entrega      VARCHAR(20)   NOT NULL,
    data_pedido       DATETIME2     NOT NULL CONSTRAINT DF_ped_data DEFAULT SYSDATETIME(),
    status            VARCHAR(30)   NOT NULL CONSTRAINT DF_ped_status DEFAULT 'PENDENTE',
    subtotal_produtos NUMERIC(10,2) NOT NULL CONSTRAINT DF_ped_sub DEFAULT 0,
    taxa_entrega      NUMERIC(10,2) NOT NULL CONSTRAINT DF_ped_taxa DEFAULT 0,
    desconto_cupom    NUMERIC(10,2) NOT NULL CONSTRAINT DF_ped_desc DEFAULT 0,
    valor_total       NUMERIC(10,2) NOT NULL CONSTRAINT DF_ped_total DEFAULT 0,
    version           BIGINT        NULL,
    CONSTRAINT PK_TB_PEDIDO PRIMARY KEY (id_pedido),
    CONSTRAINT FK_PED_CLIENTE  FOREIGN KEY (id_cliente)  REFERENCES dbo.TB_CLIENTE (id_cliente),
    CONSTRAINT FK_PED_ENDERECO FOREIGN KEY (id_endereco) REFERENCES dbo.TB_ENDERECO (id_endereco),
    CONSTRAINT FK_PED_CUPOM    FOREIGN KEY (id_cupom)    REFERENCES dbo.TB_CUPOM (id_cupom),
    CONSTRAINT CK_PED_TIPO CHECK (tipo_entrega IN ('ENTREGA','RETIRADA')),
    CONSTRAINT CK_PED_STATUS CHECK (status IN ('PENDENTE','PAGAMENTO_APROVADO','ACEITO','EM_PREPARO',
                                               'PRONTO_SAIU_ENTREGA','ENTREGUE','CANCELADO')),
    CONSTRAINT CK_PED_ENDERECO CHECK ((tipo_entrega = 'ENTREGA' AND id_endereco IS NOT NULL)
                                   OR (tipo_entrega = 'RETIRADA'))
);
GO
IF OBJECT_ID('dbo.TB_ITEM_PEDIDO') IS NULL
CREATE TABLE dbo.TB_ITEM_PEDIDO (
    id_item        INT IDENTITY(1,1) NOT NULL,
    id_pedido      INT           NOT NULL,
    id_produto     INT           NOT NULL,
    quantidade     INT           NOT NULL,
    preco_unitario NUMERIC(10,2) NOT NULL,
    observacao     VARCHAR(200)  NULL,
    CONSTRAINT PK_TB_ITEM_PEDIDO PRIMARY KEY (id_item),
    CONSTRAINT FK_ITEM_PEDIDO  FOREIGN KEY (id_pedido)  REFERENCES dbo.TB_PEDIDO (id_pedido),
    CONSTRAINT FK_ITEM_PRODUTO FOREIGN KEY (id_produto) REFERENCES dbo.TB_PRODUTO (id_produto),
    CONSTRAINT CK_ITEM_QTD CHECK (quantidade > 0)
);
GO
IF OBJECT_ID('dbo.TB_ITEM_OPCAO') IS NULL
CREATE TABLE dbo.TB_ITEM_OPCAO (
    id_item_opcao INT IDENTITY(1,1) NOT NULL,
    id_item       INT NOT NULL,
    id_opcao      INT NOT NULL,
    CONSTRAINT PK_TB_ITEM_OPCAO PRIMARY KEY (id_item_opcao),
    CONSTRAINT FK_IO_ITEM  FOREIGN KEY (id_item)  REFERENCES dbo.TB_ITEM_PEDIDO (id_item),
    CONSTRAINT FK_IO_OPCAO FOREIGN KEY (id_opcao) REFERENCES dbo.TB_OPCAO (id_opcao)
);
GO
IF OBJECT_ID('dbo.TB_HISTORICO_STATUS_PEDIDO') IS NULL
CREATE TABLE dbo.TB_HISTORICO_STATUS_PEDIDO (
    id             INT IDENTITY(1,1) NOT NULL,
    id_pedido      INT          NOT NULL,
    status         VARCHAR(30)  NOT NULL,
    data_alteracao DATETIME2    NOT NULL CONSTRAINT DF_hsp_data DEFAULT SYSDATETIME(),
    id_funcionario INT          NULL,
    motivo         VARCHAR(200) NULL,
    CONSTRAINT PK_TB_HIST_STATUS PRIMARY KEY (id),
    CONSTRAINT FK_HSP_PEDIDO FOREIGN KEY (id_pedido)      REFERENCES dbo.TB_PEDIDO (id_pedido),
    CONSTRAINT FK_HSP_FUNC   FOREIGN KEY (id_funcionario) REFERENCES dbo.TB_FUNCIONARIO (id_funcionario)
);
GO
IF OBJECT_ID('dbo.TB_PAGAMENTO') IS NULL
CREATE TABLE dbo.TB_PAGAMENTO (
    id_pagamento         INT IDENTITY(1,1) NOT NULL,
    id_pedido            INT           NOT NULL,
    forma_pagamento      VARCHAR(20)   NOT NULL,
    status_pagamento     VARCHAR(20)   NOT NULL CONSTRAINT DF_pg_status DEFAULT 'AGUARDANDO',
    valor                NUMERIC(10,2) NOT NULL,
    id_transacao_gateway VARCHAR(100)  NOT NULL,
    data_criacao         DATETIME2     NOT NULL CONSTRAINT DF_pg_data DEFAULT SYSDATETIME(),
    CONSTRAINT PK_TB_PAGAMENTO PRIMARY KEY (id_pagamento),
    CONSTRAINT FK_PG_PEDIDO FOREIGN KEY (id_pedido) REFERENCES dbo.TB_PEDIDO (id_pedido),
    CONSTRAINT UQ_PG_TRANSACAO UNIQUE (id_transacao_gateway),
    CONSTRAINT CK_PG_FORMA CHECK (forma_pagamento IN ('PIX','CARTAO')),
    CONSTRAINT CK_PG_STATUS CHECK (status_pagamento IN ('AGUARDANDO','APROVADO','RECUSADO','ESTORNADO'))
);
GO
IF OBJECT_ID('dbo.TB_AVALIACAO') IS NULL
CREATE TABLE dbo.TB_AVALIACAO (
    id_avaliacao         INT IDENTITY(1,1) NOT NULL,
    id_pedido            INT          NOT NULL,
    nota                 INT          NOT NULL,
    comentario           VARCHAR(MAX) NULL,
    resposta_restaurante VARCHAR(MAX) NULL,
    CONSTRAINT PK_TB_AVALIACAO PRIMARY KEY (id_avaliacao),
    CONSTRAINT FK_AV_PEDIDO FOREIGN KEY (id_pedido) REFERENCES dbo.TB_PEDIDO (id_pedido),
    CONSTRAINT UQ_AV_PEDIDO UNIQUE (id_pedido),
    CONSTRAINT CK_AV_NOTA CHECK (nota BETWEEN 1 AND 5)
);
GO
IF OBJECT_ID('dbo.TB_AUDITORIA') IS NULL
CREATE TABLE dbo.TB_AUDITORIA (
    id          BIGINT IDENTITY(1,1) NOT NULL,
    tabela      VARCHAR(50)  NOT NULL,
    operacao    VARCHAR(10)  NOT NULL,
    registro_id INT          NOT NULL,
    descricao   VARCHAR(300) NULL,
    usuario_bd  SYSNAME      NOT NULL CONSTRAINT DF_aud_user DEFAULT SUSER_SNAME(),
    data_hora   DATETIME2    NOT NULL CONSTRAINT DF_aud_data DEFAULT SYSDATETIME(),
    CONSTRAINT PK_TB_AUDITORIA PRIMARY KEY (id)
);
GO

-- ---------------------------------------------------------------------
-- INDICES (alem dos criados por PK/UNIQUE)
-- ---------------------------------------------------------------------
-- Historico de pedidos do cliente (ordenado do mais recente)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_pedido_cliente_data')
    CREATE NONCLUSTERED INDEX idx_pedido_cliente_data ON dbo.TB_PEDIDO (id_cliente, data_pedido DESC);
-- Painel do restaurante: pedidos por status
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_pedido_status')
    CREATE NONCLUSTERED INDEX idx_pedido_status ON dbo.TB_PEDIDO (status) INCLUDE (data_pedido, valor_total);
-- Itens do pedido (calculo de total e relatorios)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_item_pedido')
    CREATE NONCLUSTERED INDEX idx_item_pedido ON dbo.TB_ITEM_PEDIDO (id_pedido) INCLUDE (id_produto, quantidade, preco_unitario);
-- Cardapio filtrado por categoria/status
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_produto_categoria_status')
    CREATE NONCLUSTERED INDEX idx_produto_categoria_status ON dbo.TB_PRODUTO (categoria, status);
-- Expiracao de Pix pendente (job a cada minuto)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_pagamento_expiracao')
    CREATE NONCLUSTERED INDEX idx_pagamento_expiracao
        ON dbo.TB_PAGAMENTO (status_pagamento, forma_pagamento, data_criacao) INCLUDE (id_pedido);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_pagamento_pedido')
    CREATE NONCLUSTERED INDEX idx_pagamento_pedido ON dbo.TB_PAGAMENTO (id_pedido);
-- Linha do tempo de status / SLA
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_hist_status_pedido')
    CREATE NONCLUSTERED INDEX idx_hist_status_pedido ON dbo.TB_HISTORICO_STATUS_PEDIDO (id_pedido, data_alteracao);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_endereco_cliente')
    CREATE NONCLUSTERED INDEX idx_endereco_cliente ON dbo.TB_ENDERECO (id_cliente);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_grupo_produto')
    CREATE NONCLUSTERED INDEX idx_grupo_produto ON dbo.TB_GRUPO_OPCAO (id_produto);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'idx_opcao_grupo')
    CREATE NONCLUSTERED INDEX idx_opcao_grupo ON dbo.TB_OPCAO (id_grupo_opcao);
GO
