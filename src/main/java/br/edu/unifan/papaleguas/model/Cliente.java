package br.edu.unifan.papaleguas.model;

import br.edu.unifan.papaleguas.exception.ValidacaoException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

/**
 * Cliente da sanduicheria. Relacionamento 1:N -> um Cliente faz vários Pedidos.
 * LGPD: só nome, telefone, bairro e endereço de entrega (este só para quem pede entrega).
 */
@Entity
@DiscriminatorValue("CLIENTE")
public class Cliente extends Pessoa {

    @Column(length = 60)
    private String bairro;

    @Column(length = 160)
    private String endereco;

    @OneToMany(mappedBy = "cliente")
    private List<Pedido> pedidos = new ArrayList<>();

    @Override
    public String getTipoDescricao() {
        return "Cliente";
    }

    @Override
    public void validar() throws ValidacaoException {
        super.validar(); // reaproveita a validação de Pessoa
        if (vazio(getTelefone())) {
            throw new ValidacaoException("Informe o telefone do cliente (para avisar do pedido).");
        }
    }

    public boolean temEndereco() {
        return !vazio(endereco);
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro == null ? null : bairro.trim();
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco == null ? null : endereco.trim();
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }
}
