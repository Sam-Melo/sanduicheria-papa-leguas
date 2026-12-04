package br.edu.unifan.papaleguas.model;

import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.util.Formatos;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Pedido (comanda). Relacionamentos:
 *  - N:1 com Cliente (opcional: pedido de balcão pode ser sem cadastro)
 *  - N:1 com Funcionario (quem atendeu)
 *  - 1:N com ItemPedido (cascade: salvar o pedido salva os itens juntos)
 */
@Entity
@Table(name = "pedido")
public class Pedido extends EntidadeBase {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;

    @Column(nullable = false)
    private LocalDate data = LocalDate.now();

    @Column(nullable = false)
    private LocalTime hora = LocalTime.now().withNano(0);

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPedido tipo = TipoPedido.BALCAO;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false, length = 20)
    private FormaPagamento formaPagamento = FormaPagamento.PIX;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPedido status = StatusPedido.EM_PREPARO;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ItemPedido> itens = new ArrayList<>();

    /** Mantém os dois lados do relacionamento ligados. */
    public void adicionarItem(ItemPedido item) {
        item.setPedido(this);
        itens.add(item);
    }

    public void removerItem(ItemPedido item) {
        itens.remove(item);
        item.setPedido(null);
    }

    @Override
    public void validar() throws ValidacaoException {
        if (itens.isEmpty()) {
            throw new ValidacaoException("Adicione pelo menos um item ao pedido.");
        }
        for (ItemPedido item : itens) {
            item.validar(); // polimorfismo: cada item valida a si mesmo
        }
        if (tipo == TipoPedido.ENTREGA && (cliente == null || !cliente.temEndereco())) {
            throw new ValidacaoException("Pedido para entrega precisa de um cliente com endereço cadastrado.");
        }
        if (formaPagamento == null) {
            throw new ValidacaoException("Escolha a forma de pagamento.");
        }
    }

    public BigDecimal getTotal() {
        return itens.stream().map(ItemPedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getTotalTexto() {
        return Formatos.dinheiro(getTotal());
    }

    public String getClienteNome() {
        return cliente == null ? "Balcão (sem cadastro)" : cliente.getNome();
    }

    public String getItensTexto() {
        return itens.stream().map(ItemPedido::toString).collect(Collectors.joining("; "));
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public TipoPedido getTipo() {
        return tipo;
    }

    public void setTipo(TipoPedido tipo) {
        this.tipo = tipo;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }
}
