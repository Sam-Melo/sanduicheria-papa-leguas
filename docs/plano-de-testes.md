# Plano de Testes Manuais

Responsável pelos testes: [nome]. Data: [  /  /  ].
Como fazer: siga os passos de cada caso, compare com o resultado esperado e marque OK ou FALHOU. Se falhar, anote o que aconteceu e avise a equipe.

| Nº | O que testar | Passos | Resultado esperado | Resultado |
|---|---|---|---|---|
| T01 | Cadastrar produto | Cardápio > Novo > preencher nome, preço, categoria e marcar ingredientes > Salvar | Mensagem "Produto salvo" e produto aparece na tabela | [ ] |
| T02 | Validação do produto | Cardápio > Novo > preencher só o nome > Salvar | Mensagem pedindo a categoria ou o preço; nada é gravado | [ ] |
| T03 | Alterar produto | Clicar num produto > mudar o preço > Salvar | Novo preço aparece na tabela | [ ] |
| T04 | Excluir ingrediente em uso | Ingredientes > clicar em Bacon > Excluir | Mensagem "Não é possível excluir..." | [ ] |
| T05 | Busca e filtro | Cardápio > digitar "bacon" na busca; depois filtrar por Bebidas | Só aparecem os produtos correspondentes | [ ] |
| T06 | Cadastrar cliente | Clientes > preencher nome sem telefone > Salvar | Mensagem pedindo o telefone | [ ] |
| T07 | Pedido de balcão | Pedidos > adicionar 1 X-Burguer e 1 Coca > Registrar | Pedido aparece em amarelo (Em preparo) com total R$ 22,00 | [ ] |
| T08 | Baixa de estoque | Anotar o estoque do Pão de hambúrguer, fazer o T07 e voltar em Ingredientes | Estoque diminuiu 1 | [ ] |
| T09 | Pedido vazio | Pedidos > Registrar sem adicionar item | Mensagem "Adicione pelo menos um item ao pedido" | [ ] |
| T10 | Entrega sem endereço | Pedidos > cliente Lúcia (sem endereço) > tipo Entrega > adicionar item > Registrar | Mensagem pedindo cliente com endereço | [ ] |
| T11 | Falta de estoque | Pedidos > adicionar 5 X-Bacon > Registrar | Mensagem "Estoque insuficiente de Bacon" e nada é gravado | [ ] |
| T12 | Entrada de estoque | Ingredientes > clicar em Bacon > quantidade 20 > Dar entrada; repetir o T11 | Estoque do bacon sobe 20; o pedido agora é aceito | [ ] |
| T13 | Marcar entregue | Pedidos > clicar num pedido Em preparo > Marcar como entregue | Situação muda para Entregue | [ ] |
| T14 | Cancelar devolve estoque | Anotar o estoque, cancelar um pedido e voltar em Ingredientes | Ingredientes voltaram ao estoque | [ ] |
| T15 | Relatórios | Relatórios > testar os 4 tipos no período da última semana | Tabelas preenchidas; cancelados não entram no total | [ ] |
| T16 | Exportar CSV | Relatórios > Exportar > abrir o arquivo no Excel | Planilha abre com acentos corretos | [ ] |
| T17 | Backup e restauração | Fazer cópia > cadastrar um cliente > Restaurar cópia | O cliente cadastrado depois da cópia some | [ ] |
| T18 | Backup automático | Fechar o sistema e abrir a pasta PapaLeguas\backups | Existe um arquivo novo com a data e hora do fechamento | [ ] |
