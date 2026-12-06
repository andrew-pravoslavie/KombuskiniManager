package br.com.kombuskini.boundary.repository;

import br.com.kombuskini.entity.ItemPedido;
import br.com.kombuskini.entity.Pedido;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PedidoDAO {
    Pedido save(Pedido pedido);
    void update (Pedido pedido);
    void update(Connection conn, Pedido pedido) throws SQLException;
    void delete (int id);
    void delete(Connection conn, int id) throws SQLException;
    Optional<Pedido> findBy(int id);
    List<Pedido> findAll();
    void saveItem (int PedidoId, ItemPedido item);
}
