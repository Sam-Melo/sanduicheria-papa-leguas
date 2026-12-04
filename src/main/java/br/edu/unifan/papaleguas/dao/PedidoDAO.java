package br.edu.unifan.papaleguas.dao;

import br.edu.unifan.papaleguas.exception.NegocioException;
import br.edu.unifan.papaleguas.model.Ingrediente;
import br.edu.unifan.papaleguas.model.Pedido;
import br.edu.unifan.papaleguas.model.StatusPedido;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class PedidoDAO extends GenericDAO<Pedido> {

    public PedidoDAO() {
        super(Pedido.class, "data DESC, e.hora DESC");
    }

    public List<Pedido> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT DISTINCT p FROM Pedido p WHERE p.data BETWEEN :ini AND :fim "
                            + "ORDER BY p.data DESC, p.hora DESC", Pedido.class)
                    .setParameter("ini", inicio)
                    .setParameter("fim", fim)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Grava o pedido E movimenta o estoque NA MESMA TRANSAÇÃO:
     * ou tudo dá certo, ou nada é gravado (atomicidade).
     *
     * @param variacao id do ingrediente -> quanto somar no estoque (negativo = baixa)
     */
    public Pedido salvarComEstoque(Pedido pedido, Map<Long, Integer> variacao) throws NegocioException {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        boolean eraNovo = pedido.isNova();
        try {
            tx.begin();
            for (Map.Entry<Long, Integer> e : variacao.entrySet()) {
                Ingrediente ing = em.find(Ingrediente.class, e.getKey());
                int novo = ing.getEstoque() + e.getValue();
                if (novo < 0) {
                    throw new NegocioException("Estoque insuficiente de " + ing.getNome()
                            + " (tem " + ing.getEstoque() + " " + ing.getUnidade() + ").");
                }
                ing.setEstoque(novo); // entidade gerenciada: o JPA grava sozinho no commit
            }
            Pedido salvo;
            if (pedido.isNova()) {
                em.persist(pedido); // cascade grava os itens juntos
                salvo = pedido;
            } else {
                salvo = em.merge(pedido);
            }
            tx.commit();
            return salvo;
        } catch (NegocioException e) {
            desfazer(tx, pedido, eraNovo);
            throw e;
        } catch (PersistenceException e) {
            desfazer(tx, pedido, eraNovo);
            throw new NegocioException("Erro ao gravar o pedido no banco de dados. Tente novamente.", e);
        } finally {
            em.close();
        }
    }

    /** Rollback + limpa os ids gerados, para o mesmo pedido poder ser registrado de novo. */
    private void desfazer(EntityTransaction tx, Pedido pedido, boolean eraNovo) {
        if (tx.isActive()) tx.rollback();
        if (eraNovo) {
            pedido.setId(null);
            pedido.getItens().forEach(i -> i.setId(null));
        }
    }

    public long contarPorStatus(StatusPedido status) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(p) FROM Pedido p WHERE p.status = :s", Long.class)
                    .setParameter("s", status)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
