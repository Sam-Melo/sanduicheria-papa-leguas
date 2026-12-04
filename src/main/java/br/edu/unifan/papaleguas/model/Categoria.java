package br.edu.unifan.papaleguas.model;

import br.edu.unifan.papaleguas.exception.ValidacaoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Categoria do cardápio (Sanduíches, Bebidas, Porções). 1:N -> uma Categoria tem vários Produtos. */
@Entity
@Table(name = "categoria")
public class Categoria extends EntidadeBase {

    @Column(nullable = false, unique = true, length = 60)
    private String nome;

    @OneToMany(mappedBy = "categoria")
    private List<Produto> produtos = new ArrayList<>();

    public Categoria() {
    }

    public Categoria(String nome) {
        setNome(nome);
    }

    @Override
    public void validar() throws ValidacaoException {
        if (vazio(nome)) {
            throw new ValidacaoException("Informe o nome da categoria.");
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }

    public List<Produto> getProdutos() {
        return produtos;
    }

    @Override
    public String toString() {
        return nome;
    }
}
