package br.com.kombuskini.control;

import br.com.kombuskini.boundary.repository.RelatorioDAO;
import br.com.kombuskini.entity.LinhaRelatorioVendas;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RelatorioControl {
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String LINHA_DUPLA = "=".repeat(78);
    private static final String LINHA_SIMPLES = "-".repeat(78);

    private final RelatorioDAO relatorioDAO;

    public RelatorioControl(RelatorioDAO relatorioDAO) {
        this.relatorioDAO = relatorioDAO;
    }

    /*
     * Gera o relatório de vendas (pedidos ENVIADOS e FINALIZADOS) do período
     * e devolve o texto pronto, o mesmo que é exibido na tela e salvo no TXT.
     */
    public String gerarRelatorioVendas(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null) {
            throw new IllegalArgumentException("Informe a data inicial e a data final.");
        }
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data inicial não pode ser posterior à data final.");
        }

        List<LinhaRelatorioVendas> linhas = relatorioDAO.relatorioVendas(inicio, fim);
        return formatar(linhas, inicio, fim);
    }

    /*
     * Nome sugerido para o arquivo, ex.: relatorio_vendas_2026-12-01_a_2026-12-31.txt
     */
    public String nomeArquivo(LocalDate inicio, LocalDate fim) {
        return "relatorio_vendas_" + inicio + "_a_" + fim + ".txt";
    }

    private String formatar(List<LinhaRelatorioVendas> linhas, LocalDate inicio, LocalDate fim) {
        StringBuilder sb = new StringBuilder();
        sb.append("KOMBUSKINI MANAGER - RELATÓRIO DE VENDAS\n");
        sb.append("Período: ").append(inicio.format(DATA)).append(" a ").append(fim.format(DATA)).append('\n');
        sb.append("Pedidos considerados: ENVIADO e FINALIZADO (pela data do pedido)\n");
        sb.append("Gerado em: ").append(LocalDateTime.now().format(DATA_HORA)).append('\n');
        sb.append(LINHA_DUPLA).append('\n');

        if (linhas.isEmpty()) {
            sb.append("Nenhuma venda enviada ou finalizada no período.\n");
            sb.append(LINHA_DUPLA).append('\n');
            return sb.toString();
        }

        // Agrupa as linhas por cliente, mantendo a ordem que veio do banco
        Map<Integer, List<LinhaRelatorioVendas>> porCliente = new LinkedHashMap<>();
        for (LinhaRelatorioVendas l : linhas) {
            porCliente.computeIfAbsent(l.getClienteId(), id -> new ArrayList<>()).add(l);
        }

        int quantidadeTotal = 0;
        double valorTotal = 0;
        for (List<LinhaRelatorioVendas> doCliente : porCliente.values()) {
            LinhaRelatorioVendas primeira = doCliente.get(0);
            sb.append('\n');
            sb.append("CLIENTE: ").append(primeira.getClienteNome())
              .append(" (ID ").append(primeira.getClienteId()).append(")\n");
            sb.append(String.format("%-6s %-22s %8s %8s %14s %15s%n",
                    "ID", "Produto (cor)", "Pedidos", "Qtd.", "Preço unit.", "Total"));
            sb.append(LINHA_SIMPLES).append('\n');

            int quantidadeCliente = 0;
            double valorCliente = 0;
            for (LinhaRelatorioVendas l : doCliente) {
                sb.append(String.format("%-6d %-22s %8d %8d %14s %15s%n",
                        l.getKombuskiniId(), cortar(l.getCor(), 22), l.getPedidos(), l.getQuantidade(),
                        moeda(l.getPrecoUnitario()), moeda(l.getTotal())));
                quantidadeCliente += l.getQuantidade();
                valorCliente += l.getTotal();
            }
            sb.append(LINHA_SIMPLES).append('\n');
            sb.append(String.format("%-38s %8d %14s %15s%n",
                    "Subtotal do cliente", quantidadeCliente, "", moeda(valorCliente)));

            quantidadeTotal += quantidadeCliente;
            valorTotal += valorCliente;
        }

        sb.append('\n').append(LINHA_DUPLA).append('\n');
        sb.append(String.format("%-38s %8d %14s %15s%n", "TOTAL GERAL", quantidadeTotal, "", moeda(valorTotal)));
        sb.append(String.format("Clientes atendidos: %d%n", porCliente.size()));
        return sb.toString();
    }

    private static String moeda(double valor) {
        return String.format(PT_BR, "R$ %,.2f", valor);
    }

    private static String cortar(String texto, int max) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }
}
