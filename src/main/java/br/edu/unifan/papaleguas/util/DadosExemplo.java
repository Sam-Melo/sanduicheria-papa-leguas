package br.edu.unifan.papaleguas.util;

import br.edu.unifan.papaleguas.dao.CategoriaDAO;
import br.edu.unifan.papaleguas.dao.ClienteDAO;
import br.edu.unifan.papaleguas.dao.FuncionarioDAO;
import br.edu.unifan.papaleguas.dao.IngredienteDAO;
import br.edu.unifan.papaleguas.dao.ProdutoDAO;
import br.edu.unifan.papaleguas.model.Categoria;
import br.edu.unifan.papaleguas.model.Cliente;
import br.edu.unifan.papaleguas.model.FormaPagamento;
import br.edu.unifan.papaleguas.model.Funcionario;
import br.edu.unifan.papaleguas.model.Ingrediente;
import br.edu.unifan.papaleguas.model.ItemPedido;
import br.edu.unifan.papaleguas.model.Pedido;
import br.edu.unifan.papaleguas.model.Produto;
import br.edu.unifan.papaleguas.model.TipoPedido;
import br.edu.unifan.papaleguas.service.PedidoService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Popula o banco com um cardápio e DADOS FICTÍCIOS na primeira execução, para a demonstração.
 * LGPD: nenhum dado real de cliente vai para o repositório.
 * Na implantação, os clientes e pedidos de exemplo podem ser apagados pelas próprias telas.
 */
public final class DadosExemplo {

    private DadosExemplo() {
    }

    public static void carregarSeVazio() throws Exception {
        if (new ProdutoDAO().contar() > 0) {
            return;
        }
        CategoriaDAO categorias = new CategoriaDAO();
        Categoria sanduiches = categorias.salvar(new Categoria("Sanduíches"));
        Categoria bebidas = categorias.salvar(new Categoria("Bebidas"));
        Categoria porcoes = categorias.salvar(new Categoria("Porções"));

        IngredienteDAO ing = new IngredienteDAO();
        Ingrediente pao = ing.salvar(new Ingrediente("Pão de hambúrguer", "un", 60, 15));
        Ingrediente paoFrances = ing.salvar(new Ingrediente("Pão francês", "un", 40, 10));
        Ingrediente hamburguer = ing.salvar(new Ingrediente("Hambúrguer bovino", "un", 50, 15));
        Ingrediente queijo = ing.salvar(new Ingrediente("Queijo muçarela", "fatia", 80, 20));
        Ingrediente presunto = ing.salvar(new Ingrediente("Presunto", "fatia", 70, 20));
        Ingrediente bacon = ing.salvar(new Ingrediente("Bacon", "porção", 6, 10)); // já em falta: aparece no relatório
        Ingrediente ovo = ing.salvar(new Ingrediente("Ovo", "un", 30, 12));
        Ingrediente salada = ing.salvar(new Ingrediente("Alface e tomate", "porção", 40, 10));
        Ingrediente batata = ing.salvar(new Ingrediente("Batata frita", "porção", 25, 8));
        Ingrediente coca = ing.salvar(new Ingrediente("Coca-Cola lata", "lata", 48, 12));
        Ingrediente guarana = ing.salvar(new Ingrediente("Guaraná lata", "lata", 36, 12));
        Ingrediente suco = ing.salvar(new Ingrediente("Polpa de fruta", "un", 20, 6));

        ProdutoDAO produtos = new ProdutoDAO();
        Produto xBurguer = produtos.salvar(produto("X-Burguer", "Pão, hambúrguer, queijo e salada", "16.00", sanduiches, pao, hamburguer, queijo, salada));
        Produto xBacon = produtos.salvar(produto("X-Bacon", "Pão, hambúrguer, queijo, bacon e salada", "21.00", sanduiches, pao, hamburguer, queijo, bacon, salada));
        Produto xTudo = produtos.salvar(produto("X-Tudo Papa-Léguas", "O mais pedido: hambúrguer, queijo, presunto, bacon, ovo e salada", "27.00", sanduiches, pao, hamburguer, queijo, presunto, bacon, ovo, salada));
        Produto misto = produtos.salvar(produto("Misto Quente", "Pão francês, queijo e presunto na chapa", "9.00", sanduiches, paoFrances, queijo, presunto));
        Produto batataP = produtos.salvar(produto("Batata Frita", "Porção individual", "14.00", porcoes, batata));
        Produto cocaP = produtos.salvar(produto("Coca-Cola lata", "350 ml", "6.00", bebidas, coca));
        produtos.salvar(produto("Guaraná lata", "350 ml", "5.50", bebidas, guarana));
        Produto sucoP = produtos.salvar(produto("Suco natural", "Copo 400 ml, sabor do dia", "8.00", bebidas, suco));

        ClienteDAO clientes = new ClienteDAO();
        Cliente c1 = clientes.salvar(cliente("Carla Cliente Fictícia", "(62) 90000-1001", "Jardim das Oliveiras", "Rua Exemplo 10, Qd 1 Lt 2"));
        Cliente c2 = clientes.salvar(cliente("Pedro Cliente Fictício", "(62) 90000-1002", "Centro", "Av. Exemplo 200"));
        Cliente c3 = clientes.salvar(cliente("Lúcia Cliente Fictícia", "(62) 90000-1003", "Village Garavelo", null));

        FuncionarioDAO funcionarios = new FuncionarioDAO();
        Funcionario atendente = funcionarios.salvar(funcionario("Atendente Exemplo", "(62) 90000-2001", "Atendente"));
        funcionarios.salvar(funcionario("Chapeiro Exemplo", "(62) 90000-2002", "Chapeiro"));

        // Pedidos de exemplo nos últimos dias (registrados pelo serviço: já dão baixa no estoque)
        PedidoService service = new PedidoService();
        LocalDate hoje = LocalDate.now();
        service.registrar(pedido(c1, atendente, hoje.minusDays(2), "19:10", TipoPedido.ENTREGA, FormaPagamento.PIX,
                new ItemPedido(xTudo, 2, "um sem cebola"), new ItemPedido(cocaP, 2, null)));
        service.registrar(pedido(null, atendente, hoje.minusDays(2), "19:40", TipoPedido.BALCAO, FormaPagamento.DINHEIRO,
                new ItemPedido(misto, 1, null), new ItemPedido(sucoP, 1, null)));
        service.registrar(pedido(c2, atendente, hoje.minusDays(1), "20:05", TipoPedido.ENTREGA, FormaPagamento.CREDITO,
                new ItemPedido(xBacon, 1, null), new ItemPedido(batataP, 1, null), new ItemPedido(cocaP, 1, null)));
        service.registrar(pedido(c3, atendente, hoje.minusDays(1), "20:30", TipoPedido.BALCAO, FormaPagamento.DEBITO,
                new ItemPedido(xBurguer, 2, null)));
        service.registrar(pedido(c1, atendente, hoje, "18:50", TipoPedido.ENTREGA, FormaPagamento.PIX,
                new ItemPedido(xTudo, 1, "bem passado")));
    }

    private static Produto produto(String nome, String desc, String preco, Categoria c, Ingrediente... ings) {
        Produto p = new Produto();
        p.setNome(nome);
        p.setDescricao(desc);
        p.setPreco(new BigDecimal(preco));
        p.setCategoria(c);
        p.setIngredientes(new HashSet<>(Set.of(ings)));
        return p;
    }

    private static Cliente cliente(String nome, String tel, String bairro, String endereco) {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setTelefone(tel);
        c.setBairro(bairro);
        c.setEndereco(endereco);
        return c;
    }

    private static Funcionario funcionario(String nome, String tel, String funcao) {
        Funcionario f = new Funcionario();
        f.setNome(nome);
        f.setTelefone(tel);
        f.setFuncao(funcao);
        return f;
    }

    private static Pedido pedido(Cliente c, Funcionario f, LocalDate data, String hora,
                                 TipoPedido tipo, FormaPagamento pag, ItemPedido... itens) {
        Pedido p = new Pedido();
        p.setCliente(c);
        p.setFuncionario(f);
        p.setData(data);
        p.setHora(LocalTime.parse(hora));
        p.setTipo(tipo);
        p.setFormaPagamento(pag);
        for (ItemPedido i : itens) {
            p.adicionarItem(i);
        }
        return p;
    }
}
