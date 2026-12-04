package br.edu.unifan.papaleguas.dao;

import br.edu.unifan.papaleguas.model.Ingrediente;
import jakarta.persistence.EntityManager;

import java.util.List;

public class IngredienteDAO extends GenericDAO<Ingrediente> {

    public IngredienteDAO() {
        super(Ingrediente.class, "nome");
    }

    /** Ingredientes no estoque mínimo ou abaixo: a lista de compras (JPQL). */
    public List<Ingrediente> listarEmFalta() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT i FROM Ingrediente i WHERE i.estoque <= i.estoqueMinimo "
                    + "ORDER BY i.estoque, i.nome", Ingrediente.class).getResultList();
        } finally {
            em.close();
        }
    }
}
