# Dicionário de Dados – delivery_facil (SQL Server 2022)

IDs `INT IDENTITY` conforme o documento de visão. Valores monetários em `NUMERIC(10,2)`.

## TB_CLIENTE
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_cliente | INT IDENTITY | Não | PK | Identificador |
| nome | VARCHAR(100) | Não |  | Nome |
| telefone | VARCHAR(15) | Não | UNIQUE | Telefone com DDD (apenas números) |
| email | VARCHAR(150) | Sim | CHECK contém @ | E-mail opcional |
| telefone_verificado | BIT | Não | DEFAULT 0 | Verificado por OTP |

## TB_FUNCIONARIO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_funcionario | INT IDENTITY | Não | PK | Identificador |
| nome | VARCHAR(100) | Não |  | Nome |
| papel | VARCHAR(20) | Não | CHECK OPERADOR/GESTOR | Papel de acesso |

## TB_AREA_ENTREGA
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_area | INT IDENTITY | Não | PK | Identificador |
| bairro | VARCHAR(100) | Não | UNIQUE | Bairro atendido |
| taxa_entrega | NUMERIC(10,2) | Não | CHECK >= 0 | Taxa de entrega |
| pedido_minimo | NUMERIC(10,2) | Não | DEFAULT 0 | Pedido mínimo (subtotal) |

## TB_ENDERECO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_endereco | INT IDENTITY | Não | PK | Identificador |
| id_cliente | INT | Não | FK → TB_CLIENTE | Dono do endereço |
| rua | VARCHAR(150) | Não |  |  |
| numero | VARCHAR(10) | Não |  |  |
| complemento | VARCHAR(100) | Sim |  |  |
| bairro | VARCHAR(100) | Não |  | Deve constar em TB_AREA_ENTREGA para entrega |
| cep | VARCHAR(9) | Não | CHECK formato | 00000-000 ou 00000000 |
| referencia | VARCHAR(150) | Sim |  |  |
| latitude | NUMERIC(10,7) | Não |  | Geocodificação |
| longitude | NUMERIC(10,7) | Não |  | Geocodificação |
| disponivel_entrega | BIT | Não | DEFAULT 0 | 1 se o bairro está na área de cobertura |

## TB_PRODUTO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_produto | INT IDENTITY | Não | PK | Identificador |
| nome | VARCHAR(100) | Não |  |  |
| descricao | VARCHAR(MAX) | Sim |  |  |
| preco | NUMERIC(10,2) | Não | CHECK > 0 | Preço atual |
| categoria | VARCHAR(50) | Não |  |  |
| foto_url | VARCHAR(255) | Sim |  |  |
| status | VARCHAR(20) | Não | CHECK ATIVO/PAUSADO | Produto pausado não entra em carrinhos |

## TB_HISTORICO_PRODUTO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id | INT IDENTITY | Não | PK |  |
| id_produto | INT | Não | FK → TB_PRODUTO |  |
| id_funcionario | INT | Não | FK → TB_FUNCIONARIO | Quem alterou |
| campo | VARCHAR(20) | Não |  | PRECO ou STATUS |
| valor_anterior | VARCHAR(100) | Sim |  |  |
| valor_novo | VARCHAR(100) | Sim |  |  |
| data_hora | DATETIME2 | Não | DEFAULT SYSDATETIME() |  |

## TB_GRUPO_OPCAO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_grupo_opcao | INT IDENTITY | Não | PK |  |
| id_produto | INT | Não | FK → TB_PRODUTO |  |
| nome | VARCHAR(50) | Não |  | Ex.: Tamanho, Adicionais |
| obrigatorio | BIT | Não |  |  |
| min_selecoes | INT | Não | CHECK min ≤ max |  |
| max_selecoes | INT | Não |  |  |

## TB_OPCAO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_opcao | INT IDENTITY | Não | PK |  |
| id_grupo_opcao | INT | Não | FK → TB_GRUPO_OPCAO |  |
| nome | VARCHAR(50) | Não |  |  |
| preco_adicional | NUMERIC(10,2) | Não | DEFAULT 0, CHECK ≥ 0 |  |

## TB_CUPOM
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_cupom | INT IDENTITY | Não | PK |  |
| codigo | VARCHAR(30) | Não | UNIQUE |  |
| percentual | NUMERIC(5,2) | Não | CHECK 0–100 | Desconto % |
| ativo | BIT | Não | DEFAULT 1 |  |

## TB_PEDIDO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_pedido | INT IDENTITY | Não | PK |  |
| id_cliente | INT | Não | FK → TB_CLIENTE |  |
| id_endereco | INT | Sim | FK → TB_ENDERECO | Nulo se retirada |
| id_cupom | INT | Sim | FK → TB_CUPOM |  |
| tipo_entrega | VARCHAR(20) | Não | CHECK ENTREGA/RETIRADA |  |
| data_pedido | DATETIME2 | Não | DEFAULT SYSDATETIME() |  |
| status | VARCHAR(30) | Não | CHECK (7 status), DEFAULT PENDENTE |  |
| subtotal_produtos | NUMERIC(10,2) | Não |  |  |
| taxa_entrega | NUMERIC(10,2) | Não |  | 0 na retirada |
| desconto_cupom | NUMERIC(10,2) | Não |  |  |
| valor_total | NUMERIC(10,2) | Não |  | subtotal + taxa − desconto |
| version | BIGINT | Sim |  | Controle otimista (JPA @Version) |

## TB_ITEM_PEDIDO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_item | INT IDENTITY | Não | PK |  |
| id_pedido | INT | Não | FK → TB_PEDIDO |  |
| id_produto | INT | Não | FK → TB_PRODUTO |  |
| quantidade | INT | Não | CHECK > 0 |  |
| preco_unitario | NUMERIC(10,2) | Não |  | Congelado (produto + adicionais) |
| observacao | VARCHAR(200) | Sim |  |  |

## TB_ITEM_OPCAO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_item_opcao | INT IDENTITY | Não | PK |  |
| id_item | INT | Não | FK → TB_ITEM_PEDIDO |  |
| id_opcao | INT | Não | FK → TB_OPCAO |  |

## TB_HISTORICO_STATUS_PEDIDO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id | INT IDENTITY | Não | PK |  |
| id_pedido | INT | Não | FK → TB_PEDIDO |  |
| status | VARCHAR(30) | Não |  |  |
| data_alteracao | DATETIME2 | Não | DEFAULT SYSDATETIME() |  |
| id_funcionario | INT | Sim | FK → TB_FUNCIONARIO | Nulo = sistema |
| motivo | VARCHAR(200) | Sim |  | Obrigatório em cancelamentos (regra na API) |

## TB_PAGAMENTO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_pagamento | INT IDENTITY | Não | PK |  |
| id_pedido | INT | Não | FK → TB_PEDIDO |  |
| forma_pagamento | VARCHAR(20) | Não | CHECK PIX/CARTAO |  |
| status_pagamento | VARCHAR(20) | Não | CHECK AGUARDANDO/APROVADO/RECUSADO/ESTORNADO |  |
| valor | NUMERIC(10,2) | Não |  |  |
| id_transacao_gateway | VARCHAR(100) | Não | UNIQUE | Somente referência; nenhum dado de cartão |
| data_criacao | DATETIME2 | Não | DEFAULT SYSDATETIME() | Base da expiração do Pix |

## TB_AVALIACAO
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id_avaliacao | INT IDENTITY | Não | PK |  |
| id_pedido | INT | Não | FK → TB_PEDIDO, UNIQUE | Uma avaliação por pedido |
| nota | INT | Não | CHECK 1–5 |  |
| comentario | VARCHAR(MAX) | Sim |  |  |
| resposta_restaurante | VARCHAR(MAX) | Sim |  |  |

## TB_AUDITORIA
| Coluna | Tipo | Nulo | Restrição | Descrição |
|---|---|---|---|---|
| id | BIGINT IDENTITY | Não | PK |  |
| tabela | VARCHAR(50) | Não |  |  |
| operacao | VARCHAR(10) | Não |  |  |
| registro_id | INT | Não |  |  |
| descricao | VARCHAR(300) | Sim |  |  |
| usuario_bd | SYSNAME | Não | DEFAULT SUSER_SNAME() |  |
| data_hora | DATETIME2 | Não | DEFAULT SYSDATETIME() |  |

## Índices
| Nome | Tabela | Colunas | Motivo |
|---|---|---|---|
| idx_pedido_cliente_data | TB_PEDIDO | id_cliente, data_pedido DESC | Histórico do cliente |
| idx_pedido_status | TB_PEDIDO | status (INCLUDE data_pedido, valor_total) | Painel do restaurante |
| idx_item_pedido | TB_ITEM_PEDIDO | id_pedido (INCLUDE id_produto, quantidade, preco_unitario) | Totais e relatórios |
| idx_produto_categoria_status | TB_PRODUTO | categoria, status | Cardápio |
| idx_pagamento_expiracao | TB_PAGAMENTO | status_pagamento, forma_pagamento, data_criacao | Expiração do Pix |
| idx_pagamento_pedido | TB_PAGAMENTO | id_pedido | Pagamentos do pedido |
| idx_hist_status_pedido | TB_HISTORICO_STATUS_PEDIDO | id_pedido, data_alteracao | Linha do tempo / SLA |
| idx_endereco_cliente, idx_grupo_produto, idx_opcao_grupo | FKs | — | Joins |

## Rotinas
| Objeto | Tipo | Função |
|---|---|---|
| fn_subtotal_pedido | Função | Soma preco_unitario × quantidade |
| fn_taxa_entrega_bairro | Função | Taxa do bairro (NULL = fora da área) |
| fn_valor_total_pedido | Função | subtotal + taxa − desconto do cupom |
| sp_resumo_pedido | Procedure | Cabeçalho + itens do pedido |
| sp_relatorio_vendas | Procedure | Vendas por dia (COUNT/SUM/AVG/MAX) |
| sp_expirar_pix_pendentes | Procedure | Cancela pedidos com Pix pendente > N min |
| trg_pedido_status_final | Trigger | Impede mudar status de pedido Entregue/Cancelado |
| trg_avaliacao_somente_entregue | Trigger | Avaliação só para pedido Entregue |
| trg_produto_auditoria | Trigger | Audita alteração de preço/status feita direto no banco |
