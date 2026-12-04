package br.edu.unifan.papaleguas.model;

import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.util.Formatos;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Produto do cardápio (X-Tudo, Misto Quente, Coca lata...).
 *  - N:1 com Categoria
 *  - N:N com Ingrediente (tabela intermediária produto_ingrediente = "receita")
 */
@Entity
@Table(name = "produto")
public class Produto extends EntidadeBase {

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 250)
    private String descricao;

    /** BigDecimal para dinheiro: double erra centavos (0.1 + 0.2 = 0.30000000000000004). */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco = BigDecimal.ZERO;

    private Boolean ativo = true;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "produto_ingrediente",
            joinColumns = @JoinColumn(name = "produto_id"),
            inverseJoinColumns = @JoinColumn(name = "ingrediente_id"))
    private Set<Ingrediente> ingredientes = new HashSet<>();

    @Override
    public void validar() throws ValidacaoException {
        if (vazio(nome)) throw new ValidacaoException("Informe o nome do produto.");
        if (categoria == null) throw new ValidacaoException("Escolha a categoria do produto.");
        if (preco == null || preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacaoException("Informe um preço maior que zero.");
        }
        if (ingredientes.isEmpty()) {
            throw new ValidacaoException("Marque pelo menos um ingrediente (para bebidas, o próprio item, ex.: Coca lata).");
        }
    }

    public String getIngredientesTexto() {
        return ingredientes.stream().map(Ingrediente::getNome).sorted().collect(Collectors.joining(", "));
    }

    public String getPrecoTexto() {
        return Formatos.dinheiro(preco);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome == null ? null : nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public boolean isAtivo() {
        return ativo == null || ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Set<Ingrediente> getIngredientes() {
        return ingredientes;
    }

    public void setIngredientes(Set<Ingrediente> ingredientes) {
        this.ingredientes = ingredientes;
    }

    @Override
    public String toString() {
        return nome + " - " + getPrecoTexto();
    }
}
