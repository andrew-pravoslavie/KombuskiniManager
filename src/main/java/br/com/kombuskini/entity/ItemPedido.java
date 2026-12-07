package br.com.kombuskini.entity;

public class ItemPedido {
    private final Kombuskini kombuskini;
    private int quantidade;
    private final double precoUnitario;

    public ItemPedido(Kombuskini kombuskini, int quantidade, double precoUnitario) {
        if (kombuskini == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        this.kombuskini = kombuskini;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public void adicionar(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("A quantidade a ser adicionada deve ser maior que zero.");
        }
        this.quantidade += n;
    }

    public void remover(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("A quantidade a ser removida deve ser maior que zero.");
        }
        if (quantidade < n) {
            throw new IllegalArgumentException(
                "Quantidade insuficiente para remover " + n + " unidades. Quantidade atual: " + quantidade
            );
        }
        this.quantidade -= n;
    }

    public double getPrecoTotal() {
        return precoUnitario * quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public Kombuskini getKombuskini() {
        return kombuskini;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
