package br.edu.unifan.papaleguas.controller;

import br.edu.unifan.papaleguas.dao.IngredienteDAO;
import br.edu.unifan.papaleguas.dao.PedidoDAO;
import br.edu.unifan.papaleguas.dao.RelatorioDAO;
import br.edu.unifan.papaleguas.model.Ingrediente;
import br.edu.unifan.papaleguas.model.StatusPedido;
import br.edu.unifan.papaleguas.util.Formatos;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/** Tela inicial: o resumo do dia da sanduicheria. */
public class InicioController {

    @FXML private Label lblPedidosHoje;
    @FXML private Label lblFaturamentoHoje;
    @FXML private Label lblTicketMedio;
    @FXML private Label lblEmPreparo;
    @FXML private Label lblEmFalta;
    @FXML private ListView<String> lstEmFalta;

    @FXML
    private void initialize() {
        RelatorioDAO rel = new RelatorioDAO();
        LocalDate hoje = LocalDate.now();
        long pedidos = rel.quantidadePedidos(hoje, hoje);
        BigDecimal faturamento = rel.faturamento(hoje, hoje);
        BigDecimal ticket = pedidos == 0 ? BigDecimal.ZERO
                : faturamento.divide(BigDecimal.valueOf(pedidos), 2, RoundingMode.HALF_UP);

        lblPedidosHoje.setText(String.valueOf(pedidos));
        lblFaturamentoHoje.setText(Formatos.dinheiro(faturamento));
        lblTicketMedio.setText(Formatos.dinheiro(ticket));
        lblEmPreparo.setText(String.valueOf(new PedidoDAO().contarPorStatus(StatusPedido.EM_PREPARO)));

        List<Ingrediente> emFalta = new IngredienteDAO().listarEmFalta();
        lblEmFalta.setText(String.valueOf(emFalta.size()));
        lstEmFalta.setItems(FXCollections.observableArrayList(emFalta.stream()
                .map(i -> i.getNome() + ": " + i.getEstoque() + " " + i.getUnidade()
                        + " (mínimo " + i.getEstoqueMinimo() + ")")
                .toList()));
    }
}
