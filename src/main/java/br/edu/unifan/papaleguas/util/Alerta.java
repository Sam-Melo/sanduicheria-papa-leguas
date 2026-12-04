package br.edu.unifan.papaleguas.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/** Mensagens padronizadas para o usuario (texto simples, sem termos tecnicos). */
public final class Alerta {

    private Alerta() {
    }

    public static void info(String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, "Tudo certo", mensagem);
    }

    public static void aviso(String mensagem) {
        mostrar(Alert.AlertType.WARNING, "Atenção", mensagem);
    }

    public static void erro(String mensagem) {
        mostrar(Alert.AlertType.ERROR, "Não foi possível concluir", mensagem);
    }

    public static boolean confirmar(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirmar");
        alert.setHeaderText(null);
        Optional<ButtonType> r = alert.showAndWait();
        return r.isPresent() && r.get() == ButtonType.YES;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}
