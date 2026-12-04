package br.edu.unifan.papaleguas.util;

import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.time.format.DateTimeFormatter;

/** Formata datas (dd/MM/aaaa) e dinheiro (R$ 1.234,56) no padrão brasileiro. */
public final class Formatos {

    public static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formatos() {
    }

    public static String dinheiro(BigDecimal valor) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        return nf.format(valor == null ? BigDecimal.ZERO : valor);
    }

    /** Lê "12,50", "12.50" ou "R$ 12,50" e devolve BigDecimal. */
    public static BigDecimal lerDinheiro(String texto) {
        if (texto == null || texto.isBlank()) return null;
        String limpo = texto.replace("R$", "").replace(" ", "").trim();
        if (limpo.contains(",")) limpo = limpo.replace(".", "").replace(",", ".");
        return new BigDecimal(limpo);
    }

    public static String data(LocalDate d) {
        return d == null ? "" : d.format(DATA_BR);
    }

    public static <S> void colunaData(TableColumn<S, LocalDate> coluna) {
        coluna.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean vazio) {
                super.updateItem(item, vazio);
                setText(vazio || item == null ? "" : item.format(DATA_BR));
            }
        });
    }

    public static void calendarioBr(DatePicker picker) {
        picker.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate d) {
                return data(d);
            }

            @Override
            public LocalDate fromString(String s) {
                return s == null || s.isBlank() ? null : LocalDate.parse(s.trim(), DATA_BR);
            }
        });
    }
}
