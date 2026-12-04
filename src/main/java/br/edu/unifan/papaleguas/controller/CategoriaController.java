package br.edu.unifan.papaleguas.controller;

import br.edu.unifan.papaleguas.dao.CategoriaDAO;
import br.edu.unifan.papaleguas.exception.NegocioException;
import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.model.Categoria;
import br.edu.unifan.papaleguas.util.Alerta;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class CategoriaController {

    @FXML private TextField txtNome;
    @FXML private TextField txtBusca;
    @FXML private TableView<Categoria> tabela;

    private final CategoriaDAO dao = new CategoriaDAO();
    private Categoria atual = new Categoria();
    private FilteredList<Categoria> filtrada;

    @FXML
    private void initialize() {
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, sel) -> {
            if (sel != null) preencher(sel);
        });
        txtBusca.textProperty().addListener((obs, a, texto) ->
                filtrada.setPredicate(c -> texto == null || texto.isBlank()
                        || c.getNome().toLowerCase().contains(texto.toLowerCase())));
        carregar();
    }

    private void carregar() {
        filtrada = new FilteredList<>(FXCollections.observableArrayList(dao.listarTodos()));
        tabela.setItems(filtrada);
    }

    private void preencher(Categoria c) {
        atual = c;
        txtNome.setText(c.getNome());
    }

    @FXML
    private void novo() {
        atual = new Categoria();
        txtNome.clear();
        tabela.getSelectionModel().clearSelection();
        txtNome.requestFocus();
    }

    @FXML
    private void salvar() {
        try {
            atual.setNome(txtNome.getText());
            dao.salvar(atual);
            Alerta.info("Categoria salva.");
            carregar();
            novo();
        } catch (ValidacaoException | NegocioException e) {
            Alerta.aviso(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        Categoria sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Alerta.aviso("Selecione uma categoria na tabela.");
            return;
        }
        if (!Alerta.confirmar("Excluir a categoria \"" + sel.getNome() + "\"?")) return;
        try {
            dao.excluir(sel);
            carregar();
            novo();
        } catch (NegocioException e) {
            Alerta.erro(e.getMessage());
        }
    }
}
