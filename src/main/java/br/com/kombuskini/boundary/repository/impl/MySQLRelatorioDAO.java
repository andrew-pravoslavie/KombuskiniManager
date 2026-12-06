package br.com.kombuskini.boundary.repository.impl;

import br.com.kombuskini.boundary.repository.RelatorioDAO;
import br.com.kombuskini.entity.LinhaRelatorioVendas;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MySQLRelatorioDAO implements RelatorioDAO {

    // Chamada à stored procedure definida em database/procedures.sql
    @Override
    public List<LinhaRelatorioVendas> relatorioVendas(LocalDate inicio, LocalDate fim) {
        String sql = "{CALL sp_relatorio_vendas(?, ?)}";
        List<LinhaRelatorioVendas> linhas = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setDate(1, Date.valueOf(inicio));
            stmt.setDate(2, Date.valueOf(fim));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    linhas.add(new LinhaRelatorioVendas(
                            rs.getInt("cliente_id"),
                            rs.getString("cliente_nome"),
                            rs.getInt("kombuskini_id"),
                            rs.getString("cor"),
                            rs.getInt("pedidos"),
                            rs.getInt("quantidade"),
                            rs.getDouble("preco_unitario"),
                            rs.getDouble("total")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao gerar relatório de vendas: " + e.getMessage(), e);
        }
        return linhas;
    }
}
