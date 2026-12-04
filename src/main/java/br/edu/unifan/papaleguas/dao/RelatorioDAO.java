package br.edu.unifan.papaleguas.dao;

import br.edu.unifan.papaleguas.model.ItemRelatorio;
import br.edu.unifan.papaleguas.model.StatusPedido;
import br.edu.unifan.papaleguas.util.Formatos;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

/**
 * Consultas JPQL que geram os RELATÓRIOS da sanduicheria.
 * Pedidos CANCELADOS não entram em nenhuma soma.
 * Cada linha volta como Object[] {descrição, quantidade, valor} e vira um ItemRelatorio.
 */
public class RelatorioDAO {

    /** Relatório 1: faturamento por dia (quanto vendeu em cada dia do período). */
    public List<ItemRelatorio> faturamentoPorDia(LocalDate inicio, LocalDate fim) {
        return consultar(
                "SELECT p.data, COUNT(DISTINCT p.id), SUM(i.precoUnitario * i.quantidade) "
                        + "FROM Pedido p JOIN p.itens i "
                        + "WHERE p.data BETWEEN :inicio AND :fim AND p.status <> :cancelado "
                        + "GROUP BY p.data ORDER BY p.data",
                inicio, fim, d -> Formatos.data((LocalDate) d));
    }

    /** Relatório 2: produtos mais vendidos (o que mais sai do cardápio). */
    public List<ItemRelatorio> produtosMaisVendidos(LocalDate inicio, LocalDate fim) {
        return consultar(
                "SELECT pr.nome, SUM(i.quantidade), SUM(i.precoUnitario * i.quantidade) "
                        + "FROM ItemPedido i JOIN i.produto pr JOIN i.pedido p "
                        + "WHERE p.data BETWEEN :inicio AND :fim AND p.status <> :cancelado "
                        + "GROUP BY pr.id, pr.nome ORDER BY SUM(i.quantidade) DESC, pr.nome",
                inicio, fim, String::valueOf);
    }

    /** Relatório 3: vendas por forma de pagamento (conferência do caixa). */
    public List<ItemRelatorio> vendasPorFormaPagamento(LocalDate inicio, LocalDate fim) {
        return consultar(
                "SELECT p.formaPagamento, COUNT(DISTINCT p.id), SUM(i.precoUnitario * i.quantidade) "
                        + "FROM Pedido p JOIN p.itens i "
                        + "WHERE p.data BETWEEN :inicio AND :fim AND p.status <> :cancelado "
                        + "GROUP BY p.formaPagamento ORDER BY SUM(i.precoUnitario * i.quantidade) DESC",
                inicio, fim, String::valueOf);
    }

    /** Relatório 4: vendas por bairro (para onde mais vai entrega; alcance na comunidade). */
    public List<ItemRelatorio> vendasPorBairro(LocalDate inicio, LocalDate fim) {
        return consultar(
                "SELECT c.bairro, COUNT(DISTINCT p.id), SUM(i.precoUnitario * i.quantidade) "
                        + "FROM Pedido p JOIN p.cliente c JOIN p.itens i "
                        + "WHERE p.data BETWEEN :inicio AND :fim AND p.status <> :cancelado "
                        + "GROUP BY c.bairro ORDER BY COUNT(DISTINCT p.id) DESC",
                inicio, fim, b -> b == null ? "(sem bairro)" : b.toString());
    }

    /** Indicador: faturamento total do período. */
    public BigDecimal faturamento(LocalDate inicio, LocalDate fim) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            BigDecimal total = em.createQuery(
                            "SELECT SUM(i.precoUnitario * i.quantidade) FROM Pedido p JOIN p.itens i "
                                    + "WHERE p.data BETWEEN :inicio AND :fim AND p.status <> :cancelado",
                            BigDecimal.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fim", fim)
                    .setParameter("cancelado", StatusPedido.CANCELADO)
                    .getSingleResult();
            return total == null ? BigDecimal.ZERO : total;
        } finally {
            em.close();
        }
    }

    /** Indicador: quantidade de pedidos (não cancelados) no período. */
    public long quantidadePedidos(LocalDate inicio, LocalDate fim) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(p) FROM Pedido p "
                            + "WHERE p.data BETWEEN :inicio AND :fim AND p.status <> :cancelado", Long.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fim", fim)
                    .setParameter("cancelado", StatusPedido.CANCELADO)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    private List<ItemRelatorio> consultar(String jpql, LocalDate inicio, LocalDate fim,
                                          Function<Object, String> descricao) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> linhas = em.createQuery(jpql, Object[].class)
                    .setParameter("inicio", inicio)
                    .setParameter("fim", fim)
                    .setParameter("cancelado", StatusPedido.CANCELADO)
                    .getResultList();
            return linhas.stream()
                    .map(l -> new ItemRelatorio(descricao.apply(l[0]),
                            ((Number) l[1]).longValue(),
                            l[2] == null ? BigDecimal.ZERO : new BigDecimal(l[2].toString())))
                    .toList();
        } finally {
            em.close();
        }
    }
}
