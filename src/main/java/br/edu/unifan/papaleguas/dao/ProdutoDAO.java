package br.edu.unifan.papaleguas.dao;

import br.edu.unifan.papaleguas.model.Produto;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ProdutoDAO extends GenericDAO<Produto> {

    public ProdutoDAO() {
        super(Produto.class, "nome");
    }

    /** Só os produtos à venda (o que aparece na tela de pedido). */
    public List<Produto> listarAtivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Produto p WHERE p.ativo = true "
                    + "ORDER BY p.categoria.nome, p.nome", Produto.class).getResultList();
        } finally {
            em.close();
        }
    }
}
