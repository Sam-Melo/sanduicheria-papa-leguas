package br.edu.unifan.papaleguas.controller;

import br.edu.unifan.papaleguas.dao.ClienteDAO;
import br.edu.unifan.papaleguas.exception.NegocioException;
import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.model.Cliente;
import br.edu.unifan.papaleguas.util.Alerta;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ClienteController {

    @FXML private TextField txtNome;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtBairro;
    @FXML private TextField txtEndereco;
    @FXML private TextField txtBusca;
    @FXML private TableView<Cliente> tabela;

    private final ClienteDAO dao = new ClienteDAO();
    private Cliente atual = new Cliente();
    private FilteredList<Cliente> filtrada;

    @FXML
    private void initialize() {
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, sel) -> {
            if (sel != null) preencher(sel);
        });
        // Busca por nome, telefone OU bairro
        txtBusca.textProperty().addListener((obs, a, texto) -> filtrada.setPredicate(c -> {
            if (texto == null || texto.isBlank()) return true;
            String t = texto.toLowerCase();
            String digitos = t.replaceAll("\\D", "");
            return c.getNome().toLowerCase().contains(t)
                    || (!digitos.isEmpty() && c.getTelefone() != null
                        && c.getTelefone().replaceAll("\\D", "").contains(digitos))
                    || (c.getBairro() != null && c.getBairro().toLowerCase().contains(t));
        }));
        carregar();
    }

    private void carregar() {
        filtrada = new FilteredList<>(FXCollections.observableArrayList(dao.listarTodos()));
        tabela.setItems(filtrada);
    }

    private void preencher(Cliente c) {
        atual = c;
        txtNome.setText(c.getNome());
        txtTelefone.setText(c.getTelefone());
        txtBairro.setText(c.getBairro());
        txtEndereco.setText(c.getEndereco());
    }

    @FXML
    private void novo() {
        atual = new Cliente();
        txtNome.clear();
        txtTelefone.clear();
        txtBairro.clear();
        txtEndereco.clear();
        tabela.getSelectionModel().clearSelection();
        txtNome.requestFocus();
    }

    @FXML
    private void salvar() {
        try {
            atual.setNome(txtNome.getText());
            atual.setTelefone(txtTelefone.getText());
            atual.setBairro(txtBairro.getText());
            atual.setEndereco(txtEndereco.getText());
            dao.salvar(atual);
            Alerta.info("Cliente salvo.");
            carregar();
            novo();
        } catch (ValidacaoException | NegocioException e) {
            Alerta.aviso(e.getMessage());
        }
    }

    @FXML
    private void excluir() {
        Cliente sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Alerta.aviso("Selecione um cliente na tabela.");
            return;
        }
        if (!Alerta.confirmar("Excluir o cliente \"" + sel.getNome() + "\"?\n"
                + "(LGPD: use esta opção quando a pessoa pedir para apagar seus dados.)")) return;
        try {
            dao.excluir(sel);
            carregar();
            novo();
        } catch (NegocioException e) {
            Alerta.erro(e.getMessage());
        }
    }
}
