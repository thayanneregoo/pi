# DeliveryFácil – API REST para delivery próprio de restaurantes

**Disciplinas:** Banco de Dados Aplicado · Estrutura de Dados · Programação Orientada a Objetos · Arquitetura de Software e IHM
**Professor:** Fred
**Equipe:** Bruno Nicácio de Lima, Thayanne Fernanda, Fernando Alves, Wellington Muniz e Caio Cardoso

## Objetivo
Controlar pedidos, clientes, cardápio e entregas de um restaurante, reduzindo a dependência de marketplaces (iFood) e do controle manual por WhatsApp/telefone.

## Problemática
Falta de controle estruturado de pedidos, cardápio, área de entrega e pagamentos, hoje manuais ou sujeitos à comissão de marketplace.

## Público-alvo
Restaurantes de pequeno e médio porte com operação de delivery própria.

## Tecnologias
Java 21 · Maven · Spring Boot 4 (Web MVC, Data JPA, Validation) · Hibernate · SQL Server 2022 · Docker Compose · springdoc-openapi (Swagger).

## Arquitetura (pacotes)
`models` (entidades: `pessoa`, `produto`, `pedido`, `pagamento`, `enums`) · `repositories` · `interfaces` · `services` (regras de negócio) · `controllers` · `dtos` · `exceptions`

**POO:** `Pessoa` (classe abstrata) → `Cliente` e `Funcionario`; `InterfaceCrud<T,ID>` implementada pelos serviços de cadastro; polimorfismo via `StatusPedido.proximo()`.

## Estórias × implementação
| Estória | Onde |
|---|---|
| 1 Cliente (guest checkout, OTP) | `ClienteService`: telefone único, formato com DDD, e-mail com @, OTP de 6 dígitos (5 min), exclusão/anonimização LGPD |
| 2 Endereço | `EnderecoService`: CEP válido, lat/long obrigatórios (geocodificação no front), bairro fora de `TB_AREA_ENTREGA` ⇒ `disponivelEntrega=false` (retirada continua permitida) |
| 3 Produto | `ProdutoService`: só GESTOR (header `X-Funcionario-Id`), preço > 0, histórico de preço/status com usuário e data/hora |
| 4 Grupo de opção | `criarGrupo`: min ≤ max, obrigatório ⇒ min ≥ 1 |
| 5 Pedido | `PedidoService.criar`: cliente com telefone verificado, status inicial Pendente, endereço dentro da área |
| 6 Itens | `adicionarItem`: produto ativo, quantidade > 0, validação de grupos obrigatórios/min/max, preço unitário congelado |
| 7 Total | `Pedido.recalcular()`: `total = subtotal + taxa − desconto`; retirada ⇒ taxa 0; recalcula ao mudar itens/endereço/cupom |
| 8 Pagamento | `PagamentoService`: webhook idempotente, Pix pendente > 15 min cancela o pedido (`@Scheduled`), só referência do gateway |
| 9 Status | `atualizarStatus`: fluxo validado, cancelamento com motivo, cliente só cancela em Pendente, histórico com responsável, alerta de SLA |
| 10 Avaliação | `AvaliacaoService`: só Entregue, uma por pedido, nota 1–5, resposta do restaurante |

## Endpoints principais (Swagger completo em `/swagger-ui.html`)
| Verbo | Rota |
|---|---|
| POST/GET/PUT/DELETE | `/api/clientes`, `/api/clientes/{id}` |
| POST | `/api/clientes/{id}/otp` · `/api/clientes/{id}/otp/verificar` |
| POST/GET/PUT/DELETE | `/api/clientes/{id}/enderecos` |
| POST/GET/PUT/DELETE | `/api/areas-entrega` · `/api/cupons` |
| POST/GET/PUT/PATCH | `/api/produtos` · `/api/produtos/{id}/status` · `/api/produtos/{id}/grupos` |
| POST | `/api/pedidos` · `/api/pedidos/{id}/itens` |
| PUT/DELETE | `/api/pedidos/{id}/entrega` · `/api/pedidos/{id}/cupom` · `/api/pedidos/{id}/itens/{itemId}` |
| PATCH | `/api/pedidos/{id}/status` (header `X-Funcionario-Id`) |
| POST | `/api/pedidos/{id}/cancelar` · `/api/pedidos/{id}/pagamentos` · `/api/pagamentos/webhook` · `/api/pedidos/{id}/avaliacao` |
| GET | `/api/pedidos?status=`, `/api/pedidos/{id}/historico`, `/api/pedidos/fora-do-sla`, `/api/pedidos/relatorio/por-status`, `/api/pedidos/relatorio/mais-vendidos` |

## Tratamento de erros
`400` validação/JSON inválido · `401` cabeçalho de funcionário ausente · `403` papel sem permissão · `404` não encontrado · `405/415` método/tipo inválido · `409` duplicidade/conflito (telefone, avaliação repetida, pagamento em andamento) · `422` regra de negócio · `500` erro interno.

## SGBD – justificativa
SQL Server é o SGBD exigido pelo projeto e atende bem ao domínio: transações ACID (pedido + itens + pagamento atômicos), constraints `CHECK`/`UNIQUE`/FK que reforçam as regras no banco, triggers, procedures e funções T-SQL, índices com `INCLUDE` para as consultas mais frequentes e imagem oficial para Docker (sem instalação no laboratório).

## Como executar
```bash
mvn -B -DskipTests package
docker compose up --build
```
O compose sobe o SQL Server, cria `delivery_facil`, executa `database/01..03*.sql` (modelo físico, índices, funções, procedures, triggers, carga) e inicia a API em `http://localhost:8080` · Swagger em `/swagger-ui.html`.

### Roteiro de demonstração (header `X-Funcionario-Id: 1` = gestora; `2` = operador)
1. `POST /api/clientes/3/otp` → `POST /api/clientes/3/otp/verificar` (cliente seed 3 não verificado)
2. `POST /api/pedidos` `{"clienteId":2,"tipoEntrega":"ENTREGA","enderecoId":2}`
3. `POST /api/pedidos/{id}/itens` `{"produtoId":1,"quantidade":1,"opcoesIds":[2]}` (grupo "Tamanho" é obrigatório; sem opção ⇒ 422)
4. `PUT /api/pedidos/{id}/cupom` `{"codigo":"BEMVINDO10"}`
5. `POST /api/pedidos/{id}/pagamentos` `{"formaPagamento":"PIX"}` → `POST /api/pagamentos/webhook` com `idTransacaoGateway` retornado e `"status":"APROVADO"`
6. `PATCH /api/pedidos/{id}/status` `{"novoStatus":"ACEITO"}` … até `ENTREGUE` → `POST /api/pedidos/{id}/avaliacao`

(Os IDs podem variar conforme a carga inicial.)

## Banco de dados (`database/`)
`01_modelo_fisico.sql` (tabelas, constraints, índices) · `02_rotinas.sql` (3 funções, 3 procedures, 3 triggers) · `03_carga_inicial.sql` · `04_consultas.sql` (consultas com agregação) · `DICIONARIO_DE_DADOS.md`. Modelos conceitual e lógico: anexar os diagramas do 1º ciclo.

## Premissas / itens a confirmar com o cliente
- Tabela `TB_CUPOM` (desconto percentual) foi adicionada porque as estórias citam cupom mas a estrutura não define sua origem; também `TB_HISTORICO_STATUS_PEDIDO`, `TB_HISTORICO_PRODUTO` e `TB_AUDITORIA`.
- Gateway de pagamento, envio de OTP e notificações (push/WhatsApp) são **simulados** (`NotificacaoService`, id de transação gerado na API); o código OTP é devolvido na resposta apenas para demonstração.
- SLA de preparo (30 min) e expiração do Pix (15 min) configuráveis em `application.properties`.
- Autenticação não implementada: o papel do funcionário é identificado pelo header `X-Funcionario-Id`.

## Roteiro do slide (10 min – todos apresentam)
1. Nome e integrantes · 2. Conceitos de microsserviços · 3. Conceitos e tipos de API (REST, SOAP, GraphQL, gRPC; públicas/parceiras/privadas) · 4. Descrição · 5. Problemática · 6. Público-alvo · 7. Tecnologias · 8. Dificuldades · 9. Demonstração (Swagger).
