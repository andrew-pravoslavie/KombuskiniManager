package br.com.kombuskini.control;

import br.com.kombuskini.boundary.repository.EstoqueDAO;
import br.com.kombuskini.boundary.repository.PedidoDAO;
import br.com.kombuskini.boundary.repository.impl.DatabaseConnection;
import br.com.kombuskini.entity.Cliente;
import br.com.kombuskini.entity.ItemPedido;
import br.com.kombuskini.entity.Kombuskini;
import br.com.kombuskini.entity.Pedido;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class VendaControl {
    private final PedidoDAO pedidoDAO;
    private final EstoqueDAO estoqueDAO;

    public VendaControl(PedidoDAO pedidoDAO, EstoqueDAO estoqueDAO) {
        this.pedidoDAO = pedidoDAO;
        this.estoqueDAO = estoqueDAO;
    }

    public Pedido abrirPedido(Cliente cliente) {
        Pedido pedido = new Pedido(0, cliente, LocalDate.now());
        return pedidoDAO.save(pedido);
    }

    public void adicionarItem(Pedido pedido, Kombuskini kombuskini, int quantidade) {
        pedido.adicionarProduto(kombuskini, quantidade);

        // Busca o item atualizado na lista do pedido (com a nova quantidade somada)
        ItemPedido itemAtualizado = pedido.getItens().stream()
                .filter(item -> item.getKombuskini().getId().equals(kombuskini.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Item não encontrado no pedido após adição."));

        pedidoDAO.saveItem(pedido.getId(), itemAtualizado);
    }

    /*
     * Registra o pedido e reserva o estoque.
     * Desconta todos os itens e muda o status numa única transação:
     * se faltar estoque de qualquer item, nada é descontado e o pedido
     * continua em RASCUNHO no banco.
     */
    public void registrarPedido(Pedido pedido) {
        pedido.registrar(); // valida: só RASCUNHO e com itens

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (ItemPedido item : pedido.getItens()) {
                    estoqueDAO.registrarSaida(conn,
                            item.getKombuskini().getId().intValue(), item.getQuantidade());
                }
                pedidoDAO.update(conn, pedido);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao registrar pedido: " + e.getMessage(), e);
        }
    }

    /*
     * Exclui o pedido. RASCUNHO: só apaga. REGISTRADO: devolve os itens ao
     * estoque e apaga, numa única transação. ENVIADO/FINALIZADO: proibido.
     * Retorna true se houve devolução ao estoque.
     */
    public boolean excluirPedido(Pedido pedido) {
        pedido.verificarExclusao();
        boolean devolver = pedido.reservouEstoque();

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (devolver) {
                    for (ItemPedido item : pedido.getItens()) {
                        estoqueDAO.registrarEntrada(conn,
                                item.getKombuskini().getId().intValue(), item.getQuantidade());
                    }
                }
                pedidoDAO.delete(conn, pedido.getId());
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir pedido: " + e.getMessage(), e);
        }
        return devolver;
    }

    public void enviarPedido(Pedido pedido) {
        pedido.enviar();
        pedidoDAO.update(pedido);
    }

    public void finalizarPedido(Pedido pedido) {
        pedido.finalizar();
        pedidoDAO.update(pedido);
    }
}
