-- Triggers do KombuskiniManager.
-- Registram em pedido_historico cada mudanca de status do pedido.
-- Rodar com o usuario root (o Docker faz isso sozinho ao criar o banco).

DROP TRIGGER IF EXISTS trg_pedido_ai;
DROP TRIGGER IF EXISTS trg_pedido_au;

DELIMITER $$

-- Pedido aberto: grava o status inicial (RASCUNHO)
CREATE TRIGGER trg_pedido_ai
AFTER INSERT ON pedido
FOR EACH ROW
BEGIN
    INSERT INTO pedido_historico (pedido_id, status_anterior, status_novo)
    VALUES (NEW.id, NULL, NEW.status);
END $$

-- Status mudou: grava de onde veio e para onde foi
CREATE TRIGGER trg_pedido_au
AFTER UPDATE ON pedido
FOR EACH ROW
BEGIN
    IF NEW.status <> OLD.status THEN
        INSERT INTO pedido_historico (pedido_id, status_anterior, status_novo)
        VALUES (NEW.id, OLD.status, NEW.status);
    END IF;
END $$

DELIMITER ;
