package br.com.kombuskini.entity;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.time.LocalDate;

public class Pedido {
    public enum StatusPedido {
        RASCUNHO,      // Pedido sendo montado
        REGISTRADO,    // Pedido confirmado, fechado para edição e com estoque reservado
        ENVIADO,       // Pedido enviado ao cliente
        FINALIZADO     // Pedido entregue e concluído
    }

    private int id;
    private Cliente cliente;
    private final List<ItemPedido> itens = new ArrayList<>();
    private StatusPedido status = StatusPedido.RASCUNHO;
    private LocalDate dataPedido;

    public Pedido(int id, Cliente cliente, LocalDate data) {
        if (cliente == null) {
            throw new IllegalArgumentException("O cliente é obrigatório para abrir um pedido.");
        }
        this.id = id;
        this.cliente = cliente;
        this.dataPedido = data;
    }

    //Adicionar novo item ao pedido
    public void adicionarProduto(Kombuskini produto, int quantidade) {
        adicionarProduto(produto, quantidade, produto.getPreco());
    }

    //Usado ao carregar do banco, com o preço gravado na venda
    public void adicionarProduto(Kombuskini produto, int quantidade, double precoUnitario) {
        if (status != StatusPedido.RASCUNHO) {
            throw new IllegalStateException("Não é possível alterar itens de um pedido que não está em Rascunho.");
        }
        for (ItemPedido item : itens) {
            if (item.getKombuskini().getId().equals(produto.getId())) {
                item.adicionar(quantidade);
                return;
            }
        }
        itens.add(new ItemPedido(produto, quantidade, precoUnitario));
    }

    //registra o pedido, usado pelo botão de Registrar Pedido
    public void registrar() {
        if (status != StatusPedido.RASCUNHO) {
            throw new IllegalStateException("Apenas pedidos em Rascunho podem ser registrados.");
        }
        if (itens.isEmpty()) {
            throw new IllegalStateException("Não é possível registrar um pedido sem itens.");
        }
        this.status = StatusPedido.REGISTRADO;
    }

    /*
     * Marca o pedido como enviado ao cliente.
     * Transição: REGISTRADO -> ENVIADO
     */
    public void enviar() {
        if (status != StatusPedido.REGISTRADO) {
            throw new IllegalStateException("Apenas pedidos REGISTRADOS podem ser enviados.");
        }
        this.status = StatusPedido.ENVIADO;
    }

    /**
     * Finaliza o pedido como entregue e concluído.
     * Transição: ENVIADO -> FINALIZADO
     */
    public void finalizar() {
        if (status != StatusPedido.ENVIADO) {
            throw new IllegalStateException("Apenas pedidos ENVIADOS podem ser finalizados.");
        }
        this.status = StatusPedido.FINALIZADO;
    }

    /*
     * Só pedidos em RASCUNHO ou REGISTRADO podem ser excluídos.
     */
    public void verificarExclusao() {
        if (status == StatusPedido.ENVIADO || status == StatusPedido.FINALIZADO) {
            throw new IllegalStateException("Pedidos enviados ou finalizados não podem ser excluídos.");
        }
    }

    /*
     * Indica se o pedido já descontou (reservou) seus itens do estoque.
     */
    public boolean reservouEstoque() {
        return status == StatusPedido.REGISTRADO;
    }

    /**
     * Calcula o valor total do pedido somando todos os itens.
     */
    public double getValorTotal() {
        return itens.stream().mapToDouble(ItemPedido::getPrecoTotal).sum();
    }

    // Getters e Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDate getDataPedido() {return dataPedido;}

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }
}
