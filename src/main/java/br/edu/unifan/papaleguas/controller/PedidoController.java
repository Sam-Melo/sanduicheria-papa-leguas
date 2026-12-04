package br.edu.unifan.papaleguas.controller;

import br.edu.unifan.papaleguas.dao.ClienteDAO;
import br.edu.unifan.papaleguas.dao.FuncionarioDAO;
import br.edu.unifan.papaleguas.dao.PedidoDAO;
import br.edu.unifan.papaleguas.dao.ProdutoDAO;
import br.edu.unifan.papaleguas.exception.NegocioException;
import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.model.Cliente;
import br.edu.unifan.papaleguas.model.FormaPagamento;
import br.edu.unifan.papaleguas.model.Funcionario;
import br.edu.unifan.papaleguas.model.ItemPedido;
import br.edu.unifan.papaleguas.model.Pedido;
import br.edu.unifan.papaleguas.model.Produto;
import br.edu.unifan.papaleguas.model.StatusPedido;
import br.edu.unifan.papaleguas.model.TipoPedido;
import br.edu.unifan.papaleguas.service.PedidoService;
import br.edu.unifan.papaleguas.util.Alerta;
import br.edu.unifan.papaleguas.util.Formatos;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;

/** Tela principal do dia a dia: montar a comanda e acompanhar os pedidos. */
public class PedidoController {

    // --- Novo pedido ---
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<Funcionario> cbFuncionario;
    @FXML private ComboBox<TipoPedido> cbTipo;
    @FXML private ComboBox<FormaPagamento> cbPagamento;
    @FXML private ComboBox<Produto> cbProduto;
    @FXML private Spinner<Integer> spQuantidade;
    @FXML private TextField txtObservacao;
    @FXML private TableView<ItemPedido> tabelaItens;
    @FXML private Label lblTotal;

    // --- Pedidos registrados ---
    @FXML private DatePicker dpDia;
    @FXML private ComboBox<String> cbSituacao;
    @FXML private TextField txtBusca;
    @FXML private TableView<Pedido> tabela;
    @FXML private TableColumn<Pedido, LocalDate> colData;
    @FXML private Label lblDetalhe;

    private final PedidoService service = new PedidoService();
    private final PedidoDAO dao = new PedidoDAO();
    private Pedido emMontagem = new Pedido();
    private FilteredList<Pedido> filtrada;

    @FXML
    private void initialize() {
        cbCliente.setItems(FXCollections.observableArrayList(new ClienteDAO().listarTodos()));
        cbFuncionario.setItems(FXCollections.observableArrayList(new FuncionarioDAO().listarAtivos()));
        cbTipo.setItems(FXCollections.observableArrayList(TipoPedido.values()));
        cbPagamento.setItems(FXCollections.observableArrayList(FormaPagamento.values()));
        cbProduto.setItems(FXCollections.observableArrayList(new ProdutoDAO().listarAtivos()));
        spQuantidade.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 1));

        Formatos.calendarioBr(dpDia);
        Formatos.colunaData(colData);
        dpDia.setValue(LocalDate.now());
        dpDia.valueProperty().addListener((o, a, b) -> carregar());
        cbSituacao.setItems(FXCollections.observableArrayList("Todos", "Em preparo", "Entregue", "Cancelado"));
        cbSituacao.setValue("Todos");
        cbSituacao.valueProperty().addListener((o, a, b) -> aplicarFiltro());
        txtBusca.textProperty().addListener((o, a, b) -> aplicarFiltro());

        tabela.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Pedido p, boolean vazio) {
                super.updateItem(p, vazio);
                getStyleClass().removeAll("linha-preparo", "linha-cancelada");
                if (!vazio && p != null) {
                    if (p.getStatus() == StatusPedido.EM_PREPARO) getStyleClass().add("linha-preparo");
                    else if (p.getStatus() == StatusPedido.CANCELADO) getStyleClass().add("linha-cancelada");
                }
            }
        });
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, sel) ->
                lblDetalhe.setText(sel == null ? "" : "Pedido nº " + sel.getId() + ": " + sel.getItensTexto()
                        + (sel.getCliente() != null && sel.getCliente().temEndereco()
                        ? " | Entregar em: " + sel.getCliente().getEndereco() : "")));

        novoPedido();
        carregar();
    }

    // ===================== MONTAR A COMANDA =====================

    @FXML
    private void adicionarItem() {
        Produto produto = cbProduto.getValue();
        if (produto == null) {
            Alerta.aviso("Escolha o produto.");
            return;
        }
        emMontagem.adicionarItem(new ItemPedido(produto, spQuantidade.getValue(), txtObservacao.getText()));
        cbProduto.setValue(null);
        spQuantidade.getValueFactory().setValue(1);
        txtObservacao.clear();
        atualizarItens();
    }

    @FXML
    private void removerItem() {
        ItemPedido sel = tabelaItens.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Alerta.aviso("Selecione o item que quer tirar.");
            return;
        }
        emMontagem.removerItem(sel);
        atualizarItens();
    }

    private void atualizarItens() {
        tabelaItens.setItems(FXCollections.observableArrayList(emMontagem.getItens()));
        lblTotal.setText("Total: " + emMontagem.getTotalTexto());
    }

    @FXML
    private void novoPedido() {
        emMontagem = new Pedido();
        cbCliente.setValue(null);
        cbTipo.setValue(TipoPedido.BALCAO);
        cbPagamento.setValue(FormaPagamento.PIX);
        cbProduto.setValue(null);
        txtObservacao.clear();
        atualizarItens();
    }

    @FXML
    private void registrarPedido() {
        emMontagem.setCliente(cbCliente.getValue());
        emMontagem.setFuncionario(cbFuncionario.getValue());
        emMontagem.setTipo(cbTipo.getValue());
        emMontagem.setFormaPagamento(cbPagamento.getValue());
        emMontagem.setData(LocalDate.now());
        emMontagem.setHora(java.time.LocalTime.now().withNano(0));
        try {
            Pedido salvo = service.registrar(emMontagem);
            Alerta.info("Pedido nº " + salvo.getId() + " registrado.\nTotal: " + salvo.getTotalTexto());
            novoPedido();
            dpDia.setValue(LocalDate.now());
            carregar();
        } catch (ValidacaoException | NegocioException e) {
            Alerta.aviso(e.getMessage());
        }
    }

    // ===================== ACOMPANHAR OS PEDIDOS =====================

    private void carregar() {
        LocalDate dia = dpDia.getValue() == null ? LocalDate.now() : dpDia.getValue();
        filtrada = new FilteredList<>(FXCollections.observableArrayList(dao.listarPorPeriodo(dia, dia)));
        tabela.setItems(filtrada);
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        if (filtrada == null) return;
        String situacao = cbSituacao.getValue() == null ? "Todos" : cbSituacao.getValue();
        String texto = txtBusca.getText() == null ? "" : txtBusca.getText().toLowerCase().trim();
        filtrada.setPredicate(p -> (situacao.equals("Todos") || p.getStatus().toString().equals(situacao))
                && (texto.isEmpty() || p.getClienteNome().toLowerCase().contains(texto)
                || p.getItensTexto().toLowerCase().contains(texto)));
    }

    @FXML
    private void marcarEntregue() {
        try {
            service.marcarEntregue(tabela.getSelectionModel().getSelectedItem());
            carregar();
        } catch (ValidacaoException | NegocioException e) {
            Alerta.aviso(e.getMessage());
        }
    }

    @FXML
    private void cancelarPedido() {
        Pedido sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Alerta.aviso("Selecione um pedido na tabela.");
            return;
        }
        if (!Alerta.confirmar("Cancelar o pedido nº " + sel.getId() + " (" + sel.getTotalTexto() + ")?\n"
                + "Os ingredientes voltam para o estoque.")) return;
        try {
            service.cancelar(sel);
            carregar();
        } catch (NegocioException e) {
            Alerta.aviso(e.getMessage());
        }
    }
}
