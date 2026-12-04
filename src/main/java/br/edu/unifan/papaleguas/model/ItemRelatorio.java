package br.edu.unifan.papaleguas.model;

import br.edu.unifan.papaleguas.util.Formatos;

import java.math.BigDecimal;

/** Linha de relatório (não é entidade): descrição, quantidade e valor em R$. */
public class ItemRelatorio {

    private final String descricao;
    private final long quantidade;
    private final BigDecimal valor;

    public ItemRelatorio(String descricao, long quantidade, BigDecimal valor) {
        this.descricao = descricao;
        this.quantidade = quantidade;
        this.valor = valor == null ? BigDecimal.ZERO : valor;
    }

    public String getDescricao() {
        return descricao;
    }

    public long getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getValorTexto() {
        return Formatos.dinheiro(valor);
    }
}
