# Sanduicheria Papa-Léguas: Sistema Desktop (POO II / UNIFAN)

Projeto de Extensão "Software para a Comunidade". Sistema desktop para a **Sanduicheria Papa-Léguas** (Senador Canedo, GO) controlar cardápio, estoque de ingredientes, clientes, funcionários e pedidos, que antes eram anotados em comanda de papel e caderno.

**Tecnologias:** Java 17+, JavaFX 21 (telas FXML), JPA com Hibernate 6, banco H2 embarcado, Maven.

## Como abrir no IntelliJ
1. `File > Open` e escolha a pasta do projeto (a que tem o `pom.xml`). O IntelliJ baixa as dependências sozinho.
2. Para rodar: aba Maven > `Plugins > javafx > javafx:run`, ou execute a classe `br.edu.unifan.papaleguas.Launcher`.
3. Para editar as telas: botão direito em um `.fxml` (pasta `src/main/resources/.../view`) > **Open in SceneBuilder**.

## Gerar o executável para a sanduicheria
```
mvn clean package
```
Gera `target/PapaLeguas.jar`. No computador da lanchonete (com Java 17 ou mais novo), dê dois cliques no `.jar` ou use o `executar.bat` na mesma pasta.

> Gere o `.jar` em um computador com o **mesmo sistema** do parceiro (Windows → Windows), porque o JavaFX inclui partes nativas.

## Testes
Os testes foram manuais, seguindo o roteiro em `docs/plano-de-testes.md` (cada caso com passo a passo, resultado esperado e resultado obtido).

## Onde ficam os dados
- Banco: `[pasta do usuário]/PapaLeguas/dados/papaleguas.mv.db`
- Cópias de segurança: `[pasta do usuário]/PapaLeguas/backups/` (automática ao fechar + botão manual; guarda as 30 últimas)

## Estrutura (MVC + DAO)
```
model/       entidades JPA (EntidadeBase, Pessoa, Cliente, Funcionario, Categoria, Ingrediente, Produto, Pedido, ItemPedido) + enums
dao/         JPAUtil, GenericDAO<T> (CRUD), DAOs específicos, PedidoDAO (pedido + estoque na mesma transação), RelatorioDAO (JPQL)
service/     PedidoService (regras de negócio), BackupService (cópia de segurança)
controller/  um controller por tela FXML
exception/   ValidacaoException, NegocioException (mensagens claras ao usuário)
util/        Alerta, Formatos (datas e R$), DadosExemplo (cardápio e dados fictícios)
resources/   view/*.fxml, css/estilo.css, META-INF/persistence.xml
docs/        diagrama de classes, arquitetura, requisitos e casos de uso, manual do usuário
```

## LGPD
Do cliente guardamos só nome, telefone, bairro e (para entrega) endereço. Os clientes de exemplo são fictícios. **Nunca** suba o arquivo `papaleguas.mv.db` real para o GitHub (o `.gitignore` já bloqueia).
