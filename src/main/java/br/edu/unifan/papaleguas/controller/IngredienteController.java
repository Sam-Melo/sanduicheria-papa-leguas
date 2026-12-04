package br.edu.unifan.papaleguas.controller;

import br.edu.unifan.papaleguas.dao.IngredienteDAO;
import br.edu.unifan.papaleguas.exception.NegocioException;
import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.model.Ingrediente;
import br.edu.unifan.papaleguas.util.Alerta;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Cadastro de ingredientes + ENTRADA DE ESTOQUE (quando chega compra do fornecedor). */
public class IngredienteController {

    @FXML private TextField txtNome;
    @FXML private ComboBox<String> cbUnidade;
    @FXML private Spinner<Integer> spEstoque;
    @FXML private Spinner<Integer> spMinimo;
    @FXML private Spinner<Integer> spEntrada;
    @FXML private TextField txtBusca;
    @FXML private CheckBox chkSoEmFalta;
    @FXML private TableView<Ingrediente> tabela;

    private final IngredienteDAO dao = new IngredienteDAO();
    private Ingrediente atual = new Ingrediente();
    private FilteredList<Ingrediente> filtrada;

    @FXML
    private void initialize() {
        cbUnidade.setItems(FXCollections.observableArrayList("un", "fatia", "porção", "lata", "garrafa", "kg", "pacote"));
        cbUnidade.setEditable(true);
        spEstoque.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 9999, 0));
        spMinimo.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 9999, 5));
        spEntrada.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 9999, 10));

        tabela.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Ingrediente i, boolean vazio) {
                super.updateItem(i, vazio);
                getStyleClass().remove("linha-alerta");
                if (!vazio && i != null && i.isEmFalta()) getStyleClass().add("linha-alerta");
            }
        });
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, sel) -> {
            if (sel != null) preencher(sel);
        });
        txtBusca.textProperty().addListener((obs, a, b) -> aplicarFiltro());
        chkSoEmFalta.selectedProperty().addListener((obs, a, b) -> aplicarFiltro());
        carregar();
    }

    private void carregar() {
        filtrada = new FilteredList<>(FXCollections.observableArrayList(dao.listarTodos()));
        tabela.setItems(filtrada);
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        String t = txtBusca.getText() == null ? "" : txtBusca.getText().toLowerCase().trim();
        boolean soFalta = chkSoEmFalta.isSelected();
        filtrada.setPredicate(i -> (!soFalta || i.isEmFalta())
                && (t.isEmpty() || i.getNome().toLowerCase().contains(t)));
    }

    private void preencher(Ingrediente i) {
        atual = i;
        txtNome.setText(i.getNome());
        cbUnidade.setValue(i.getUnidade());
        spEstoque.getValueFactory().setValue(i.getEstoque());
        spMinimo.getValueFactory().setValue(i.getEstoqueMinimo());
    }

    @FXML
    private void novo() {
        atual = new Ingrediente();
        txtNome.clear();
        cbUnidade.setValue("un");
        spEstoque.getValueFactory().setValue(0);
        spMinimo.getValueFactory().setValue(5);
        tabela.getSelectionModel().clearSelection();
        txtNome.requestFocus();
    }

    @FXML
    private void salvar() {
        try {
            atual.setNome(txtNome.getText());
            atual.setUnidade(cbUnidade.getValue());
            atual.setEstoque(spEstoque.getValue());
            atual.setEstoqueMinimo(spMinimo.getValue());
            dao.salvar(atual);
            Alerta.info("Ingrediente salvo.");
            carregar();
            novo();
        } catch (ValidacaoException | NegocioException e) {
            Alerta.aviso(e.getMessage());
        }
    }

    /** Chegou mercadoria: soma a quantidade ao estoque do ingrediente selecionado. */
    @FXML
    private void darEntrada() {
        Ingrediente sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Alerta.aviso("Selecione na tabela o ingrediente que chegou.");
            return;
        }
        int qtd = spEntrada.getValue();
        try {
            sel.setEstoque(sel.getEstoque() + qtd);
            dao.salvar(sel);
            Alerta.info("Entrada registrada: +" + qtd + " " + sel.getUnidade() + " de " + sel.getNome()
                    + ".\nEstoque agora: " + sel.getEstoque() + ".");
            carregar();
            novo();
        } catch (ValidacaoException | NegocioException e) {
            Alerta.aviso(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        Ingrediente sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Alerta.aviso("Selecione um ingrediente na tabela.");
            return;
        }
        if (!Alerta.confirmar("Excluir o ingrediente \"" + sel.getNome() + "\"?")) return;
        try {
            dao.excluir(sel);
            carregar();
            novo();
        } catch (NegocioException e) {
            Alerta.erro(e.getMessage());
        }
    }
}
