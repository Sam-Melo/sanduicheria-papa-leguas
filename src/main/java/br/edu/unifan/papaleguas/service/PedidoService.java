package br.edu.unifan.papaleguas.service;

import br.edu.unifan.papaleguas.dao.PedidoDAO;
import br.edu.unifan.papaleguas.exception.NegocioException;
import br.edu.unifan.papaleguas.exception.ValidacaoException;
import br.edu.unifan.papaleguas.model.Ingrediente;
import br.edu.unifan.papaleguas.model.ItemPedido;
import br.edu.unifan.papaleguas.model.Pedido;
import br.edu.unifan.papaleguas.model.StatusPedido;

import java.util.HashMap;
import java.util.Map;

/**
 * REGRAS DE NEGÓCIO do pedido (combinadas com a dona da sanduicheria):
 *  1. Pedido precisa ter pelo menos 1 item; entrega precisa de cliente com endereço.
 *  2. Produto fora do cardápio (inativo) não pode ser vendido.
 *  3. Ao registrar, dá baixa no estoque dos ingredientes; sem estoque, o pedido é recusado.
 *  4. Ao cancelar, o estoque volta. Pedido entregue ou cancelado não muda mais de situação,
 *     exceto entregue -> cancelado (devolução), que também devolve o estoque.
 */
public class PedidoService {

    private final PedidoDAO dao = new PedidoDAO();

    public Pedido registrar(Pedido pedido) throws ValidacaoException, NegocioException {
        pedido.validar();
        for (ItemPedido item : pedido.getItens()) {
            if (!item.getProduto().isAtivo()) {
                throw new NegocioException("\"" + item.getProduto().getNome() + "\" está fora do cardápio.");
            }
        }
        return dao.salvarComEstoque(pedido, consumo(pedido, -1));
    }

    public Pedido marcarEntregue(Pedido pedido) throws ValidacaoException, NegocioException {
        verificarSelecionado(pedido);
        if (pedido.getStatus() != StatusPedido.EM_PREPARO) {
            throw new NegocioException("Só pedidos \"Em preparo\" podem ser marcados como entregues.");
        }
        pedido.setStatus(StatusPedido.ENTREGUE);
        return dao.salvar(pedido);
    }

    public Pedido cancelar(Pedido pedido) throws NegocioException {
        verificarSelecionado(pedido);
        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new NegocioException("Este pedido já está cancelado.");
        }
        pedido.setStatus(StatusPedido.CANCELADO);
        return dao.salvarComEstoque(pedido, consumo(pedido, +1)); // devolve os ingredientes
    }

    /** Quanto cada ingrediente varia: cada produto consome 1 unidade de cada ingrediente da receita. */
    Map<Long, Integer> consumo(Pedido pedido, int sinal) {
        Map<Long, Integer> mapa = new HashMap<>();
        for (ItemPedido item : pedido.getItens()) {
            for (Ingrediente ing : item.getProduto().getIngredientes()) {
                mapa.merge(ing.getId(), sinal * item.getQuantidade(), Integer::sum);
            }
        }
        return mapa;
    }

    private void verificarSelecionado(Pedido pedido) throws NegocioException {
        if (pedido == null || pedido.isNova()) {
            throw new NegocioException("Selecione um pedido na tabela.");
        }
    }
}
