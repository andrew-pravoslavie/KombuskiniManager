-- Aplica no banco JA EXISTENTE as mudancas de schema.sql (CHECK, ENUM e
-- tabela de historico), sem apagar dados. Rodar uma unica vez, como root.
-- Depois dele, rodar triggers.sql.

ALTER TABLE clientes
    ADD CONSTRAINT chk_clientes_nome CHECK (TRIM(nome) <> ''),
    ADD CONSTRAINT chk_clientes_contato CHECK (
        COALESCE(NULLIF(TRIM(telefone), ''), NULLIF(TRIM(instagram), ''), NULLIF(TRIM(email), '')) IS NOT NULL
    );

ALTER TABLE kombuskinis
    ADD CONSTRAINT chk_kombuskinis_preco CHECK (preco > 0),
    ADD CONSTRAINT chk_kombuskinis_nos CHECK (quantidade_nos >= 0),
    ADD CONSTRAINT chk_kombuskinis_divisoes CHECK (quantidade_divisoes >= 0);

ALTER TABLE pedido
    MODIFY status ENUM('RASCUNHO', 'REGISTRADO', 'ENVIADO', 'FINALIZADO') NOT NULL DEFAULT 'RASCUNHO';

ALTER TABLE item_pedido
    ADD CONSTRAINT chk_item_pedido_quantidade CHECK (quantidade > 0),
    ADD CONSTRAINT chk_item_pedido_preco CHECK (preco_unitario > 0);

ALTER TABLE estoque_kombuskini
    ADD CONSTRAINT chk_estoque_quantidade CHECK (quantidade >= 0);

CREATE TABLE IF NOT EXISTS pedido_historico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    status_anterior ENUM('RASCUNHO', 'REGISTRADO', 'ENVIADO', 'FINALIZADO') NULL,
    status_novo ENUM('RASCUNHO', 'REGISTRADO', 'ENVIADO', 'FINALIZADO') NOT NULL,
    data_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pedido_id) REFERENCES pedido(id) ON DELETE CASCADE
);
