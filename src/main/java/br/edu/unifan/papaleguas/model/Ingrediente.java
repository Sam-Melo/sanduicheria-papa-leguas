package br.edu.unifan.papaleguas.model;

import br.edu.unifan.papaleguas.exception.ValidacaoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

/**
 * Ingrediente/insumo com controle de ESTOQUE (pão, hambúrguer, queijo, lata de refrigerante...).
 * N:N -> um Ingrediente é usado em vários Produtos e um Produto leva vários Ingredientes.
 * Cada produto vendido consome 1 unidade de cada ingrediente da sua receita.
 */
@Entity
@Table(name = "ingrediente")
public class Ingrediente extends EntidadeBase {

    @Column(nullable = false, unique = true, length = 80)
    private String nome;

    @Column(length = 20)
    private String unidade = "un";

    private int estoque;

    @Column(name = "estoque_minimo")
    private int estoqueMinimo = 5;

    @ManyToMany(mappedBy = "ingredientes")
    private Set<Produto> produtos = new HashSet<>();

    public Ingrediente() {
    }

    public Ingrediente(String nome, String unidade, int estoque, int estoqueMinimo) {
        setNome(nome);
        this.unidade = unidade;
        this.estoque = estoque;
        this.estoqueMinimo = estoqueMinimo;
    }

    @Override
    public void validar() throws ValidacaoException {
        if (vazio(nome)) throw new ValidacaoException("Informe o nome do ingrediente.");
        if (estoque < 0) throw new ValidacaoException("O estoque não pode ser negativo.");
        if (estoqueMinimo < 0) throw new ValidacaoException("O estoque mínimo não pode ser negativo.");
    }

    /** true quando é hora de comprar mais. */
    public boolean isEmFalta() {
        return estoque <= estoqueMinimo;
    }

    public String getSituacao() {
        if (estoque == 0) return "ACABOU";
        return isEmFalta() ? "Comprar" : "OK";
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }

    public String getUnidade() {
        return unidade;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public int getEstoque() {
        return estoque;
    }

    public void setEstoque(int estoque) {
        this.estoque = estoque;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(int estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public Set<Produto> getProdutos() {
        return produtos;
    }

    @Override
    public String toString() {
        return nome;
    }
}
