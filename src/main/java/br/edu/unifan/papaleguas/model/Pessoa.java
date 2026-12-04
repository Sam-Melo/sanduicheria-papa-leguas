package br.edu.unifan.papaleguas.model;

import br.edu.unifan.papaleguas.exception.ValidacaoException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Classe abstrata da HIERARQUIA DE HERANÇA: Pessoa -> Cliente e Pessoa -> Funcionario.
 * Mapeada com JPA em uma única tabela (SINGLE_TABLE); a coluna "tipo" diz quem é quem.
 */
@Entity
@Table(name = "pessoa")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Pessoa extends EntidadeBase {

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 20)
    private String telefone;

    /** Método abstrato: cada filha responde de um jeito (polimorfismo). */
    public abstract String getTipoDescricao();

    @Override
    public void validar() throws ValidacaoException {
        if (vazio(nome) || nome.trim().length() < 3) {
            throw new ValidacaoException("Informe o nome (pelo menos 3 letras).");
        }
        if (!vazio(telefone) && !telefone.replaceAll("\\D", "").matches("\\d{10,11}")) {
            throw new ValidacaoException("Telefone inválido. Use DDD + número, ex.: (62) 99999-0000.");
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone == null ? null : telefone.trim();
    }

    @Override
    public String toString() {
        return nome;
    }
}
