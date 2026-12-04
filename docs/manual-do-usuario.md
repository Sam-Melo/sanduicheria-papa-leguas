# Manual do Usuário: Sistema da Sanduicheria Papa-Léguas

## 1. Abrir o sistema
Dê dois cliques em **executar.bat** (ou em PapaLeguas.jar). A tela inicial mostra os pedidos e o faturamento de hoje, o ticket médio e a lista do que precisa comprar.

## 2. Lançar um pedido
1. Clique em **Pedidos** no menu da esquerda.
2. Escolha o cliente. Se for no balcão e a pessoa não quiser cadastro, deixe em branco.
3. Escolha o tipo (Balcão ou Entrega) e a forma de pagamento.
4. Escolha o produto, a quantidade e, se precisar, escreva a observação (ex.: sem cebola).
5. Clique em **+ Adicionar item**. Repita para cada lanche ou bebida.
6. Confira o total e clique em **Registrar pedido**.

O sistema não deixa registrar quando: o pedido está vazio, é entrega e o cliente não tem endereço, ou falta ingrediente no estoque.

## 3. Entregar ou cancelar
1. Na lista **Pedidos do dia** à direita, clique no pedido (os em preparo ficam em amarelo).
2. Clique em **Marcar como entregue** quando sair para o cliente.
3. Se o cliente desistir, clique em **Cancelar pedido**. Os ingredientes voltam para o estoque.

## 4. Cardápio, ingredientes, clientes e funcionários
Em todas essas telas funciona igual:
- **Novo**: limpa o formulário.
- Preencha os campos (os com * são obrigatórios) e clique em **Salvar**.
- Para alterar: clique na linha da tabela, mude o que precisar e clique em **Salvar**.
- Para apagar: clique na linha e em **Excluir**.

Dica para o cardápio: cadastre primeiro os ingredientes. Para marcar vários ingredientes na receita, segure **Ctrl** enquanto clica. Para tirar um lanche do cardápio sem apagar o histórico, desmarque **À venda**.

## 5. Estoque
- Linhas **vermelhas** em Ingredientes estão no mínimo ou abaixo: hora de comprar.
- Quando a mercadoria chegar: clique no ingrediente, informe a quantidade e clique em **Dar entrada no estoque**.

## 6. Relatórios
Em **Relatórios**, escolha o período e o tipo: faturamento por dia, produtos mais vendidos, vendas por forma de pagamento ou por bairro. A aba **Lista de compras** mostra o que falta. O botão **Exportar para planilha** salva um arquivo que abre no Excel.

## 7. Cópia de segurança (muito importante)
- O sistema faz uma cópia sozinho sempre que é fechado.
- Ao fechar o caixa, clique também em **Fazer cópia de segurança**.
- Uma vez por semana, copie a pasta `PapaLeguas\backups` (dentro da pasta do seu usuário) para um pen drive.
- Se o computador der problema: instale o sistema de novo, clique em **Restaurar cópia** e escolha o arquivo mais recente.

## 8. Privacidade (LGPD)
Cadastre só nome, telefone, bairro e, para entrega, o endereço. Se um cliente pedir para apagar seus dados, exclua o cadastro.

## 9. Problemas comuns
| Mensagem | O que fazer |
|---|---|
| "Não foi possível abrir o banco de dados" | O sistema já está aberto em outra janela. Feche e abra de novo. |
| "Estoque insuficiente de ..." | Dê entrada no estoque desse ingrediente ou ajuste o pedido. |
| "Pedido para entrega precisa de um cliente com endereço" | Cadastre o endereço do cliente em Clientes. |
| "Não é possível excluir..." | O registro está em uso. Para produtos, desmarque "À venda". |
