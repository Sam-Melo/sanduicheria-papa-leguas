# Documento de Requisitos e Casos de Uso

**Parceiro:** Sanduicheria Papa-Léguas, Senador Canedo (GO). Pequeno comércio familiar, administrado pela proprietária [nome].
**Problema:** pedidos anotados em comanda de papel e vendas somadas no caderno; não se sabe quanto vendeu no dia nem por forma de pagamento, e ingredientes acabam no meio do expediente (ex.: bacon) porque ninguém acompanha o estoque.

## Requisitos funcionais
| Código | Requisito |
|---|---|
| RF01 | Cadastrar, alterar, excluir e listar **produtos** do cardápio (nome, descrição, preço, categoria, ingredientes, à venda) |
| RF02 | Cadastrar **ingredientes** com estoque atual e estoque mínimo |
| RF03 | Registrar **entrada de estoque** quando chega mercadoria |
| RF04 | Cadastrar **categorias**, **clientes** (nome, telefone, bairro, endereço de entrega) e **funcionários** |
| RF05 | Montar e registrar **pedido** com vários itens, quantidade e observação ("sem cebola"), mostrando o total |
| RF06 | Pedido de balcão (sem cadastro) ou de entrega (cliente com endereço) e forma de pagamento |
| RF07 | Acompanhar pedidos do dia: marcar como entregue ou cancelar |
| RF08 | Buscar e filtrar em todas as listagens |
| RF09 | Relatórios: faturamento por dia, produtos mais vendidos, vendas por forma de pagamento e por bairro |
| RF10 | Lista de compras: ingredientes no estoque mínimo ou abaixo |
| RF11 | Exportar relatório para planilha (CSV) |
| RF12 | Fazer e restaurar **cópia de segurança** |
| RF13 | Painel inicial com pedidos e faturamento do dia, ticket médio, em preparo e itens para comprar |

## Regras de negócio
| Código | Regra |
|---|---|
| RN01 | Pedido precisa ter pelo menos 1 item |
| RN02 | Pedido de entrega precisa de cliente com endereço |
| RN03 | Produto fora do cardápio (inativo) não pode ser vendido |
| RN04 | Ao registrar o pedido, cada produto dá baixa de 1 unidade de cada ingrediente da receita; sem estoque, o pedido é recusado e nada é gravado |
| RN05 | Ao cancelar, os ingredientes voltam para o estoque |
| RN06 | Só pedido "Em preparo" pode ser marcado como entregue |
| RN07 | O item guarda o preço do momento da venda (mudar o cardápio não altera o histórico) |
| RN08 | Não se exclui registro em uso (ex.: ingrediente que faz parte de um produto) |

## Requisitos não funcionais
| Código | Requisito |
|---|---|
| RNF01 | Roda em computador simples, sem internet e sem servidor (H2 embarcado) |
| RNF02 | Letras grandes, poucas telas, mensagens de erro em português claro |
| RNF03 | Datas dd/mm/aaaa e valores em R$ |
| RNF04 | LGPD: só os dados necessários; sem CPF/RG; dados reais fora do repositório |
| RNF05 | Backup automático ao fechar o sistema |

## Casos de uso
**Atores:** Atendente (balcão) e Proprietária (cardápio, estoque, relatórios, backup).

### UC01: Registrar pedido
1. Atendente abre "Pedidos".
2. Escolhe o cliente (ou deixa vazio para balcão), tipo e forma de pagamento.
3. Escolhe produto, quantidade e observação e clica em "+ Adicionar item" (repete).
4. Sistema mostra o total.
5. Clica em "Registrar pedido": sistema confere RN01 a RN04, grava e dá baixa no estoque.
- **Alternativo:** regra violada → mensagem (ex.: "Estoque insuficiente de Bacon") e nada é gravado.

### UC02: Entregar ou cancelar pedido
1. Na lista "Pedidos do dia", seleciona o pedido.
2. "Marcar como entregue" ou "Cancelar pedido" (confirmação; estoque volta).

### UC03: Manter cardápio
Produto com nome, preço, categoria e ingredientes da receita; desmarcar "À venda" tira do pedido sem perder histórico.

### UC04: Controlar estoque
Cadastrar ingrediente com mínimo; quando chega mercadoria, selecionar e "Dar entrada no estoque".

### UC05: Consultar relatórios
Escolher período e tipo → ver vendas, ticket médio e lista de compras → exportar CSV.

### UC06: Cópia de segurança
Botão gera .zip; restauração escolhe o .zip e confirma.
