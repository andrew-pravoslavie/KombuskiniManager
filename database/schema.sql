CREATE TABLE IF NOT EXISTS clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    telefone VARCHAR(50),
    instagram VARCHAR(100),
    email VARCHAR(100),
    CONSTRAINT chk_clientes_nome CHECK (TRIM(nome) <> ''),
    CONSTRAINT chk_clientes_contato CHECK (
        COALESCE(NULLIF(TRIM(telefone), ''), NULLIF(TRIM(instagram), ''), NULLIF(TRIM(email), '')) IS NOT NULL
    )
);

CREATE TABLE IF NOT EXISTS kombuskinis (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cor VARCHAR(50) NOT NULL,
    quantidade_nos INT NOT NULL,
    tipo_divisoes VARCHAR(100),
    quantidade_divisoes INT NOT NULL,
    tipo_cruz VARCHAR(100),
    has_tassel TINYINT(1) NOT NULL,
    preco DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_kombuskinis_preco CHECK (preco > 0),
    CONSTRAINT chk_kombuskinis_nos CHECK (quantidade_nos >= 0),
    CONSTRAINT chk_kombuskinis_divisoes CHECK (quantidade_divisoes >= 0)
);

CREATE TABLE IF NOT EXISTS pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    status ENUM('RASCUNHO', 'REGISTRADO', 'ENVIADO', 'FINALIZADO') NOT NULL DEFAULT 'RASCUNHO',
    data_pedido DATE NOT NULL,
    FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS item_pedido (
    pedido_id INT NOT NULL,
    kombuskini_id INT NOT NULL,
    quantidade INT NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (pedido_id, kombuskini_id),
    FOREIGN KEY (pedido_id) REFERENCES pedido(id) ON DELETE CASCADE,
    FOREIGN KEY (kombuskini_id) REFERENCES kombuskinis(id) ON DELETE RESTRICT,
    CONSTRAINT chk_item_pedido_quantidade CHECK (quantidade > 0),
    CONSTRAINT chk_item_pedido_preco CHECK (preco_unitario > 0)
);

CREATE TABLE IF NOT EXISTS estoque_kombuskini (
    kombuskini_id INT PRIMARY KEY,
    quantidade INT NOT NULL DEFAULT 0,
    FOREIGN KEY (kombuskini_id) REFERENCES kombuskinis(id) ON DELETE CASCADE,
    CONSTRAINT chk_estoque_quantidade CHECK (quantidade >= 0)
);

-- Historico de mudancas de status do pedido (preenchido pelos triggers de triggers.sql)
CREATE TABLE IF NOT EXISTS pedido_historico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    status_anterior ENUM('RASCUNHO', 'REGISTRADO', 'ENVIADO', 'FINALIZADO') NULL,
    status_novo ENUM('RASCUNHO', 'REGISTRADO', 'ENVIADO', 'FINALIZADO') NOT NULL,
    data_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pedido_id) REFERENCES pedido(id) ON DELETE CASCADE
);
