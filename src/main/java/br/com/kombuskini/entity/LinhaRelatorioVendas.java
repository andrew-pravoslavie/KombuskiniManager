package br.com.kombuskini.entity;

/*
 * Uma linha do relatório de vendas: o resumo de um Kombuskini comprado
 * por um cliente no período.
 */
public class LinhaRelatorioVendas {
    private final int clienteId;
    private final String clienteNome;
    private final int kombuskiniId;
    private final String cor;
    private final int pedidos;
    private final int quantidade;
    private final double precoUnitario;
    private final double total;

    public LinhaRelatorioVendas(int clienteId, String clienteNome, int kombuskiniId, String cor,
                                int pedidos, int quantidade, double precoUnitario, double total) {
        this.clienteId = clienteId;
        this.clienteNome = clienteNome;
        this.kombuskiniId = kombuskiniId;
        this.cor = cor;
        this.pedidos = pedidos;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.total = total;
    }

    public int getClienteId() {
        return clienteId;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public int getKombuskiniId() {
        return kombuskiniId;
    }

    public String getCor() {
        return cor;
    }

    public int getPedidos() {
        return pedidos;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public double getTotal() {
        return total;
    }
}
