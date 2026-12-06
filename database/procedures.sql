-- Stored procedures do KombuskiniManager.
-- O programa executa este arquivo sozinho na abertura (classe DatabaseSetup).
-- Também pode ser rodado à mão no Workbench, depois do schema.sql.
-- O DELIMITER é necessário porque o corpo da procedure tem ";" internos.

DROP PROCEDURE IF EXISTS sp_relatorio_vendas;

DELIMITER $$

-- Relatório de vendas por cliente e, dentro de cada cliente, por produto.
-- Considera apenas pedidos ENVIADOS ou FINALIZADOS, pela data do pedido.
CREATE PROCEDURE sp_relatorio_vendas(IN p_data_inicio DATE, IN p_data_fim DATE)
BEGIN
    SELECT
        c.id                           AS cliente_id,
        c.nome                         AS cliente_nome,
        k.id                           AS kombuskini_id,
        k.cor                          AS cor,
        COUNT(DISTINCT p.id)           AS pedidos,
        SUM(ip.quantidade)             AS quantidade,
        ip.preco_unitario              AS preco_unitario,
        SUM(ip.quantidade * ip.preco_unitario) AS total
    FROM pedido p
    JOIN clientes c     ON c.id = p.cliente_id
    JOIN item_pedido ip ON ip.pedido_id = p.id
    JOIN kombuskinis k  ON k.id = ip.kombuskini_id
    WHERE p.status IN ('ENVIADO', 'FINALIZADO')
      AND p.data_pedido BETWEEN p_data_inicio AND p_data_fim
    GROUP BY c.id, c.nome, k.id, k.cor, ip.preco_unitario
    ORDER BY c.nome, c.id, k.id;
END $$

DELIMITER ;
