package br.edu.unifan.papaleguas.controller;

import br.edu.unifan.papaleguas.dao.IngredienteDAO;
import br.edu.unifan.papaleguas.dao.RelatorioDAO;
import br.edu.unifan.papaleguas.model.Ingrediente;
import br.edu.unifan.papaleguas.model.ItemRelatorio;
import br.edu.unifan.papaleguas.util.Alerta;
import br.edu.unifan.papaleguas.util.Formatos;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/**
 * Tela de RELATÓRIOS (consultas JPQL do RelatorioDAO e IngredienteDAO).
 * Pode exportar em CSV (abre no Excel) para a dona conferir o caixa e fazer as compras.
 */
public class RelatorioController {

    private static final String POR_DIA = "Faturamento por dia";
    private static final String PRODUTOS = "Produtos mais vendidos";
    private static final String PAGAMENTO = "Vendas por forma de pagamento";
    private static final String BAIRRO = "Vendas por bairro";

    @FXML private DatePicker dpInicio;
    @FXML private DatePicker dpFim;
    @FXML private ComboBox<String> cbRelatorio;
    @FXML private Label lblResumo;

    @FXML private TableView<ItemRelatorio> tabelaRelatorio;
    @FXML private TableColumn<ItemRelatorio, String> colDescricao;
    @FXML private TableColumn<ItemRelatorio, Long> colQuantidade;

    @FXML private TableView<Ingrediente> tabelaCompras;

    private final RelatorioDAO dao = new RelatorioDAO();

    @FXML
    private void initialize() {
        Formatos.calendarioBr(dpInicio);
        Formatos.calendarioBr(dpFim);
        dpInicio.setValue(LocalDate.now().minusDays(6));
        dpFim.setValue(LocalDate.now());
        cbRelatorio.setItems(FXCollections.observableArrayList(POR_DIA, PRODUTOS, PAGAMENTO, BAIRRO));
        cbRelatorio.setValue(POR_DIA);
        cbRelatorio.valueProperty().addListener((o, a, b) -> gerar());
        gerar();
    }

    @FXML
    private void gerar() {
        LocalDate ini = dpInicio.getValue();
        LocalDate fim = dpFim.getValue();
        if (ini == null || fim == null || fim.isBefore(ini)) {
            Alerta.aviso("Escolha um período válido (a data final deve ser depois da inicial).");
            return;
        }
        List<ItemRelatorio> itens = switch (cbRelatorio.getValue()) {
            case PRODUTOS -> dao.produtosMaisVendidos(ini, fim);
            case PAGAMENTO -> dao.vendasPorFormaPagamento(ini, fim);
            case BAIRRO -> dao.vendasPorBairro(ini, fim);
            default -> dao.faturamentoPorDia(ini, fim);
        };
        colDescricao.setText(switch (cbRelatorio.getValue()) {
            case PRODUTOS -> "Produto";
            case PAGAMENTO -> "Forma de pagamento";
            case BAIRRO -> "Bairro";
            default -> "Dia";
        });
        colQuantidade.setText(PRODUTOS.equals(cbRelatorio.getValue()) ? "Unidades vendidas" : "Pedidos");
        tabelaRelatorio.setItems(FXCollections.observableArrayList(itens));
        tabelaCompras.setItems(FXCollections.observableArrayList(new IngredienteDAO().listarEmFalta()));

        long pedidos = dao.quantidadePedidos(ini, fim);
        BigDecimal total = dao.faturamento(ini, fim);
        BigDecimal ticket = pedidos == 0 ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(pedidos), 2, RoundingMode.HALF_UP);
        lblResumo.setText(String.format("De %s a %s: %d pedidos, faturamento %s, ticket médio %s.",
                Formatos.data(ini), Formatos.data(fim), pedidos, Formatos.dinheiro(total), Formatos.dinheiro(ticket)));
    }

    @FXML
    private void exportarCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Salvar relatório");
        chooser.setInitialFileName("relatorio_papa_leguas.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Planilha CSV", "*.csv"));
        File arquivo = chooser.showSaveDialog(tabelaRelatorio.getScene().getWindow());
        if (arquivo == null) return;

        try (PrintWriter out = new PrintWriter(arquivo, StandardCharsets.UTF_8)) {
            out.print('﻿'); // BOM: faz o Excel reconhecer os acentos
            out.println(cbRelatorio.getValue() + ";" + lblResumo.getText());
            out.println(colDescricao.getText() + ";" + colQuantidade.getText() + ";Valor (R$)");
            for (ItemRelatorio i : tabelaRelatorio.getItems()) {
                out.println(i.getDescricao() + ";" + i.getQuantidade() + ";"
                        + i.getValor().toPlainString().replace(".", ","));
            }
            out.println();
            out.println("LISTA DE COMPRAS (ingredientes no mínimo ou abaixo)");
            out.println("Ingrediente;Estoque;Mínimo;Unidade");
            for (Ingrediente i : tabelaCompras.getItems()) {
                out.println(i.getNome() + ";" + i.getEstoque() + ";" + i.getEstoqueMinimo() + ";" + i.getUnidade());
            }
            Alerta.info("Relatório salvo em:\n" + arquivo.getAbsolutePath());
        } catch (Exception ex) {
            Alerta.erro("Não foi possível salvar o arquivo: " + ex.getMessage());
        }
    }
}
