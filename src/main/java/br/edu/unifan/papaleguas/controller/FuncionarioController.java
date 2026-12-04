package br.edu.unifan.papaleguas.controller;

import br.edu.unifan.papaleguas.dao.FuncionarioDAO;
import br.edu.unifan.papaleguas.exception.NegocioException;
import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.model.Funcionario;
import br.edu.unifan.papaleguas.util.Alerta;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class FuncionarioController {

    @FXML private TextField txtNome;
    @FXML private TextField txtTelefone;
    @FXML private ComboBox<String> cbFuncao;
    @FXML private CheckBox chkAtivo;
    @FXML private TextField txtBusca;
    @FXML private TableView<Funcionario> tabela;

    private final FuncionarioDAO dao = new FuncionarioDAO();
    private Funcionario atual = new Funcionario();
    private FilteredList<Funcionario> filtrada;

    @FXML
    private void initialize() {
        cbFuncao.setItems(FXCollections.observableArrayList("Atendente", "Chapeiro", "Entregador", "Caixa", "Proprietária"));
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, sel) -> {
            if (sel != null) preencher(sel);
        });
        txtBusca.textProperty().addListener((obs, a, texto) ->
                filtrada.setPredicate(f -> texto == null || texto.isBlank()
                        || f.getNome().toLowerCase().contains(texto.toLowerCase())));
        carregar();
    }

    private void carregar() {
        filtrada = new FilteredList<>(FXCollections.observableArrayList(dao.listarTodos()));
        tabela.setItems(filtrada);
    }

    private void preencher(Funcionario f) {
        atual = f;
        txtNome.setText(f.getNome());
        txtTelefone.setText(f.getTelefone());
        cbFuncao.setValue(f.getFuncao());
        chkAtivo.setSelected(f.isAtivo());
    }

    @FXML
    private void novo() {
        atual = new Funcionario();
        txtNome.clear();
        txtTelefone.clear();
        cbFuncao.setValue(null);
        chkAtivo.setSelected(true);
        tabela.getSelectionModel().clearSelection();
        txtNome.requestFocus();
    }

    @FXML
    private void salvar() {
        try {
            atual.setNome(txtNome.getText());
            atual.setTelefone(txtTelefone.getText());
            atual.setFuncao(cbFuncao.getValue());
            atual.setAtivo(chkAtivo.isSelected());
            dao.salvar(atual);
            Alerta.info("Funcionário salvo.");
            carregar();
            novo();
        } catch (ValidacaoException | NegocioException e) {
            Alerta.aviso(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        Funcionario sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Alerta.aviso("Selecione um funcionário na tabela.");
            return;
        }
        if (!Alerta.confirmar("Excluir o funcionário \"" + sel.getNome() + "\"?\n"
                + "Se ele já registrou pedidos, prefira apenas desmarcar \"Ativo\".")) return;
        try {
            dao.excluir(sel);
            carregar();
            novo();
        } catch (NegocioException e) {
            Alerta.erro(e.getMessage());
        }
    }
}
