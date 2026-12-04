package br.edu.unifan.papaleguas.dao;

import br.edu.unifan.papaleguas.model.Funcionario;
import jakarta.persistence.EntityManager;

import java.util.List;

public class FuncionarioDAO extends GenericDAO<Funcionario> {

    public FuncionarioDAO() {
        super(Funcionario.class, "nome");
    }

    public List<Funcionario> listarAtivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT f FROM Funcionario f WHERE f.ativo = true ORDER BY f.nome",
                    Funcionario.class).getResultList();
        } finally {
            em.close();
        }
    }
}
