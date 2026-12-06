package br.com.kombuskini.boundary.repository;

import java.sql.Connection;
import java.sql.SQLException;

public interface EstoqueDAO {
    void salvarEntrada(int kombuskiniId, int quantidade);
    void salvarSaida(int kombuskiniId, int quantidade);
    int obterQuantidade(int kombuskiniId);
    void atualizarEstoque(int kombuskiniId, int quantidade);
    void registrarSaida(Connection conn, int kombuskiniId, int quantidade) throws SQLException;
    void registrarEntrada(Connection conn, int kombuskiniId, int quantidade) throws SQLException;
}
