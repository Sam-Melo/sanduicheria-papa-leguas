package br.edu.unifan.papaleguas;

import br.edu.unifan.papaleguas.dao.JPAUtil;
import br.edu.unifan.papaleguas.service.BackupService;
import br.edu.unifan.papaleguas.util.Alerta;
import br.edu.unifan.papaleguas.util.DadosExemplo;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Ponto de entrada do JavaFX. Abre a tela principal (MainView.fxml).
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        try {
            JPAUtil.getEntityManager().close(); // abre o banco (e cria as tabelas na 1a vez)
            DadosExemplo.carregarSeVazio();
        } catch (Exception e) {
            Alerta.erro("Não foi possível abrir o banco de dados.\n"
                    + "Verifique se o sistema já não está aberto em outra janela.\n\nDetalhe: " + e.getMessage());
            throw e;
        }

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/MainView.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 760);
        scene.getStylesheets().add(App.class.getResource("css/estilo.css").toExternalForm());

        stage.setTitle("Sanduicheria Papa-Léguas - Pedidos, Cardápio e Estoque");
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    /** Ao fechar: copia de seguranca automatica e fecha o banco com seguranca. */
    @Override
    public void stop() {
        try {
            new BackupService().fazerBackup();
        } catch (Exception e) {
            System.err.println("Backup automático falhou: " + e.getMessage());
        } finally {
            JPAUtil.fechar();
        }
    }

    public static void main(String[] args) {
        // Permite o Hibernate (via Byte Buddy) rodar em versões novas do Java, como o Java 25
        System.setProperty("net.bytebuddy.experimental", "true");
        launch(args);
    }
}
