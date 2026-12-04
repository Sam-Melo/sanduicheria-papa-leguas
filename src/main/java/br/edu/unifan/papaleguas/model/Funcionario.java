package br.edu.unifan.papaleguas.model;

import br.edu.unifan.papaleguas.exception.ValidacaoException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Funcionário da sanduicheria (atendente, chapeiro, entregador). Registra os pedidos. */
@Entity
@DiscriminatorValue("FUNCIONARIO")
public class Funcionario extends Pessoa {

    @Column(length = 40)
    private String funcao;

    /** Boolean (e não boolean): na tabela única, clientes ficam com esta coluna vazia (null). */
    private Boolean ativo = true;

    @Override
    public String getTipoDescricao() {
        return "Funcionário";
    }

    @Override
    public void validar() throws ValidacaoException {
        super.validar();
        if (vazio(funcao)) {
            throw new ValidacaoException("Escolha a função do funcionário.");
        }
    }

    public String getFuncao() {
        return funcao;
    }

    public void setFuncao(String funcao) {
        this.funcao = funcao;
    }

    public boolean isAtivo() {
        return ativo == null || ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}
