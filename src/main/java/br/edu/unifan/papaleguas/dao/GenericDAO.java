package br.edu.unifan.papaleguas.dao;

import br.edu.unifan.papaleguas.exception.NegocioException;
import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.model.EntidadeBase;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;

import java.util.List;

/**
 * DAO generico: o CRUD completo (Create, Read, Update, Delete) escrito UMA vez
 * e reaproveitado por todas as entidades (ProdutoDAO, ClienteDAO...).
 *
 * @param <T> tipo da entidade
 */
public class GenericDAO<T extends EntidadeBase> {

    protected final Class<T> classe;
    private final String ordenacao;

    public GenericDAO(Class<T> classe, String campoOrdenacao) {
        this.classe = classe;
        this.ordenacao = campoOrdenacao;
    }

    /** Insere (se for nova) ou atualiza. Valida antes: polimorfismo via Validavel. */
    public T salvar(T entidade) throws ValidacaoException, NegocioException {
        entidade.validar(); // cada entidade valida do seu jeito
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T salva;
            if (entidade.isNova()) {
                em.persist(entidade);
                salva = entidade;
            } else {
                salva = em.merge(entidade);
            }
            tx.commit();
            return salva;
        } catch (PersistenceException e) {
            if (tx.isActive()) tx.rollback();
            throw new NegocioException(traduzir(e, "salvar"), e);
        } finally {
            em.close();
        }
    }

    public void excluir(T entidade) throws NegocioException {
        if (entidade == null || entidade.isNova()) {
            throw new NegocioException("Selecione um registro na tabela para excluir.");
        }
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T gerenciada = em.find(classe, entidade.getId());
            if (gerenciada != null) {
                em.remove(gerenciada);
            }
            tx.commit();
        } catch (PersistenceException e) {
            if (tx.isActive()) tx.rollback();
            throw new NegocioException(traduzir(e, "excluir"), e);
        } finally {
            em.close();
        }
    }

    public T buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(classe, id);
        } finally {
            em.close();
        }
    }

    public List<T> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT e FROM " + classe.getSimpleName() + " e ORDER BY e." + ordenacao;
            return em.createQuery(jpql, classe).getResultList();
        } finally {
            em.close();
        }
    }

    public long contar() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(e) FROM " + classe.getSimpleName() + " e", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    /** Transforma erros tecnicos do banco em mensagens que o usuario entende. */
    private String traduzir(PersistenceException e, String acao) {
        StringBuilder detalhe = new StringBuilder();
        for (Throwable t = e; t != null; t = t.getCause()) { // percorre toda a cadeia de causas
            detalhe.append(' ').append(t.getMessage());
        }
        String d = detalhe.toString().toLowerCase();
        if (acao.equals("excluir")
                && (d.contains("foreign key") || d.contains("referential") || d.contains("constraint"))) {
            return "Não é possível excluir: este registro está sendo usado em outro cadastro "
                    + "(por exemplo, um produto que já aparece em pedidos ou um ingrediente usado em produtos).";
        }
        if (d.contains("unique") || d.contains("duplicate")) {
            return "Já existe um cadastro com esses dados.";
        }
        return "Erro ao " + acao + " no banco de dados. Tente novamente.";
    }
}
