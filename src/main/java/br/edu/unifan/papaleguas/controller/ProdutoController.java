package br.edu.unifan.papaleguas.controller;

import br.edu.unifan.papaleguas.dao.CategoriaDAO;
import br.edu.unifan.papaleguas.dao.IngredienteDAO;
import br.edu.unifan.papaleguas.dao.ProdutoDAO;
import br.edu.unifan.papaleguas.exception.NegocioException;
import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.model.Categoria;
import br.edu.unifan.papaleguas.model.Ingrediente;
import br.edu.unifan.papaleguas.model.Produto;
import br.edu.unifan.papaleguas.util.Alerta;
import br.edu.unifan.papaleguas.util.Formatos;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.util.HashSet;

/** Cardápio: produtos com preço, categoria e receita (ingredientes). */
public class ProdutoController {

    @FXML private TextField txtNome;
    @FXML private TextField txtDescricao;
    @FXML private TextField txtPreco;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private CheckBox chkAtivo;
    @FXML private ListView<Ingrediente> lstIngredientes;

    @FXML private TextField txtBusca;
    @FXML private ComboBox<Categoria> cbFiltroCategoria;
    @FXML private TableView<Produto> tabela;

    private final ProdutoDAO dao = new ProdutoDAO();
    private Produto atual = new Produto();
    private FilteredList<Produto> filtrada;

    @FXML
    private void initialize() {
        lstIngredientes.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        lstIngredientes.setItems(FXCollections.observableArrayList(new IngredienteDAO().listarTodos()));
        var categorias = FXCollections.observableArrayList(new CategoriaDAO().listarTodos());
        cbCategoria.setItems(categorias);
        cbFiltroCategoria.setItems(categorias);

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, sel) -> {
            if (sel != null) preencher(sel);
        });
        txtBusca.textProperty().addListener((obs, a, b) -> aplicarFiltro());
        cbFiltroCategoria.valueProperty().addListener((obs, a, b) -> aplicarFiltro());
        carregar();
    }

    private void carregar() {
        filtrada = new FilteredList<>(FXCollections.observableArrayList(dao.listarTodos()));
        tabela.setItems(filtrada);
        aplicarFiltro();
    }

    /** BUSCA (nome/ingrediente) + FILTRO (categoria) combinados. */
    private void aplicarFiltro() {
        String texto = txtBusca.getText() == null ? "" : txtBusca.getText().toLowerCase().trim();
        Categoria cat = cbFiltroCategoria.getValue();
        filtrada.setPredicate(p -> (cat == null || cat.equals(p.getCategoria()))
                && (texto.isEmpty() || p.getNome().toLowerCase().contains(texto)
                || p.getIngredientesTexto().toLowerCase().contains(texto)));
    }

    @FXML
    private void limparFiltro() {
        txtBusca.clear();
        cbFiltroCategoria.setValue(null);
    }

    private void preencher(Produto p) {
        atual = p;
        txtNome.setText(p.getNome());
        txtDescricao.setText(p.getDescricao());
        txtPreco.setText(p.getPreco() == null ? "" : p.getPreco().toPlainString().replace(".", ","));
        cbCategoria.setValue(p.getCategoria());
        chkAtivo.setSelected(p.isAtivo());
        lstIngredientes.getSelectionModel().clearSelection();
        for (Ingrediente i : p.getIngredientes()) {
            lstIngredientes.getSelectionModel().select(i);
        }
    }

    @FXML
    private void novo() {
        atual = new Produto();
        txtNome.clear();
        txtDescricao.clear();
        txtPreco.clear();
        cbCategoria.setValue(null);
        chkAtivo.setSelected(true);
        lstIngredientes.getSelectionModel().clearSelection();
        tabela.getSelectionModel().clearSelection();
        txtNome.requestFocus();
    }

    @FXML
    private void salvar() {
        try {
            atual.setNome(txtNome.getText());
            atual.setDescricao(txtDescricao.getText());
            atual.setPreco(lerPreco());
            atual.setCategoria(cbCategoria.getValue());
            atual.setAtivo(chkAtivo.isSelected());
            atual.setIngredientes(new HashSet<>(lstIngredientes.getSelectionModel().getSelectedItems()));
            dao.salvar(atual);
            Alerta.info("Produto salvo no cardápio.");
            carregar();
            novo();
        } catch (ValidacaoException | NegocioException e) {
            Alerta.aviso(e.getMessage());
        }
    }

    private BigDecimal lerPreco() throws ValidacaoException {
        try {
            return Formatos.lerDinheiro(txtPreco.getText());
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Preço inválido. Use só números, ex.: 18,50.");
        }
    }

    @FXML
    private void excluir() {
        Produto sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Alerta.aviso("Selecione um produto na tabela.");
            return;
        }
        if (!Alerta.confirmar("Excluir \"" + sel.getNome() + "\"?\n"
                + "Se ele já foi vendido, prefira desmarcar \"À venda\" para não perder o histórico.")) return;
        try {
            dao.excluir(sel);
            carregar();
            novo();
        } catch (NegocioException e) {
            Alerta.erro(e.getMessage());
        }
    }
}
