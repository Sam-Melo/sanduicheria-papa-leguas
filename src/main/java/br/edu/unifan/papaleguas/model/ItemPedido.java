package br.edu.unifan.papaleguas.model;

import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.util.Formatos;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Item de um pedido: qual produto, quantos, por qual preço e observação ("sem cebola").
 * Guarda o preço do momento da venda: se o cardápio mudar depois, o histórico não muda.
 */
@Entity
@Table(name = "item_pedido")
public class ItemPedido extends EntidadeBase {

    @ManyToOne(optional = false)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "produto_id")
    private Produto produto;

    private int quantidade = 1;

    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    @Column(length = 120)
    private String observacao;

    public ItemPedido() {
    }

    public ItemPedido(Produto produto, int quantidade, String observacao) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = produto.getPreco();
        this.observacao = observacao == null || observacao.isBlank() ? null : observacao.trim();
    }

    @Override
    public void validar() throws ValidacaoException {
        if (produto == null) throw new ValidacaoException("Escolha o produto.");
        if (quantidade < 1) throw new ValidacaoException("A quantidade deve ser 1 ou mais.");
    }

    public BigDecimal getSubtotal() {
        return precoUnitario == null ? BigDecimal.ZERO : precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public String getSubtotalTexto() {
        return Formatos.dinheiro(getSubtotal());
    }

    public String getProdutoNome() {
        return produto == null ? "" : produto.getNome();
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    @Override
    public String toString() {
        return quantidade + "x " + getProdutoNome() + (observacao == null ? "" : " (" + observacao + ")");
    }
}
