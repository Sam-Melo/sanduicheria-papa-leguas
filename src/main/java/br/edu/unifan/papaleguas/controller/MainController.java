package br.edu.unifan.papaleguas.controller;

import br.edu.unifan.papaleguas.App;
import br.edu.unifan.papaleguas.dao.JPAUtil;
import br.edu.unifan.papaleguas.exception.NegocioException;
import br.edu.unifan.papaleguas.service.BackupService;
import br.edu.unifan.papaleguas.util.Alerta;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Path;

/**
 * Tela principal: menu lateral + area central onde as outras telas sao carregadas.
 * Navegacao simples: um clique no menu troca a tela do centro.
 */
public class MainController {

    @FXML private StackPane areaConteudo;
    @FXML private VBox menu;
    @FXML private Label lblRodape;

    private final BackupService backupService = new BackupService();

    @FXML
    private void initialize() {
        lblRodape.setText("Dados salvos em: " + JPAUtil.PASTA_DADOS);
        abrirInicio();
    }

    @FXML private void abrirInicio() { abrir("InicioView.fxml", "btnInicio"); }
    @FXML private void abrirPedidos() { abrir("PedidoView.fxml", "btnPedidos"); }
    @FXML private void abrirProdutos() { abrir("ProdutoView.fxml", "btnProdutos"); }
    @FXML private void abrirIngredientes() { abrir("IngredienteView.fxml", "btnIngredientes"); }
    @FXML private void abrirCategorias() { abrir("CategoriaView.fxml", "btnCategorias"); }
    @FXML private void abrirClientes() { abrir("ClienteView.fxml", "btnClientes"); }
    @FXML private void abrirFuncionarios() { abrir("FuncionarioView.fxml", "btnFuncionarios"); }
    @FXML private void abrirRelatorios() { abrir("RelatorioView.fxml", "btnRelatorios"); }

    @FXML
    private void fazerBackup() {
        try {
            Path arquivo = backupService.fazerBackup();
            Alerta.info("Cópia de segurança criada com sucesso:\n" + arquivo
                    + "\n\nDica: copie essa pasta para um pen drive uma vez por semana.");
        } catch (NegocioException e) {
            Alerta.erro(e.getMessage());
        }
    }

    @FXML
    private void restaurarBackup() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Escolha o arquivo de cópia de segurança");
        chooser.setInitialDirectory(JPAUtil.PASTA_BACKUP.toFile());
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Cópia de segurança (*.zip)", "*.zip"));
        File arquivo = chooser.showOpenDialog(areaConteudo.getScene().getWindow());
        if (arquivo == null) return;

        if (!Alerta.confirmar("Os dados atuais serão substituídos pelos dados da cópia \""
                + arquivo.getName() + "\".\nAntes disso, uma cópia do estado atual será guardada.\n\nContinuar?")) {
            return;
        }
        try {
            backupService.restaurar(arquivo);
            Alerta.info("Dados restaurados com sucesso.");
            abrirInicio();
        } catch (NegocioException e) {
            Alerta.erro(e.getMessage());
        }
    }

    private void abrir(String fxml, String idBotao) {
        try {
            Parent tela = FXMLLoader.load(App.class.getResource("view/" + fxml));
            areaConteudo.getChildren().setAll(tela);
            menu.getChildren().forEach(n -> n.getStyleClass().remove("menu-ativo"));
            menu.getChildren().stream()
                    .filter(n -> n instanceof Button && idBotao.equals(n.getId()))
                    .findFirst()
                    .ifPresent(n -> n.getStyleClass().add("menu-ativo"));
        } catch (Exception e) {
            e.printStackTrace();
            Alerta.erro("Erro ao abrir a tela: " + e.getMessage());
        }
    }
}
