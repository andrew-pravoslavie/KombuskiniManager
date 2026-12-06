package br.com.kombuskini.boundary.repository.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/*
 * Prepara o banco na abertura do programa: executa database/procedures.sql,
 * que apaga e recria as stored procedures. Assim o banco sempre fica com a
 * versão das procedures que está no projeto, sem rodar nada à mão.
 *
 * O arquivo é o mesmo usado pelo Docker e pelo Workbench. O build.gradle.kts
 * inclui a pasta database no classpath, por isso ele é lido como recurso.
 */
public final class DatabaseSetup {

    private static final String SCRIPT_PROCEDURES = "/procedures.sql";

    private DatabaseSetup() {
    }

    public static void criarProcedures() {
        String script = lerRecurso(SCRIPT_PROCEDURES);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            for (String comando : dividirComandos(script)) {
                stmt.execute(comando);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao criar as stored procedures: " + e.getMessage(), e);
        }
    }

    /*
     * Divide o script em comandos, respeitando as linhas "DELIMITER x"
     * (comando do cliente mysql que o JDBC não entende).
     */
    static List<String> dividirComandos(String script) {
        List<String> comandos = new ArrayList<>();
        String delimitador = ";";
        StringBuilder atual = new StringBuilder();

        for (String linha : script.split("\\R")) {
            String texto = linha.trim();

            if (texto.toUpperCase().startsWith("DELIMITER ")) {
                delimitador = texto.substring("DELIMITER ".length()).trim();
                continue;
            }
            // Comentários e linhas vazias fora de um comando são ignorados
            if (atual.length() == 0 && (texto.isEmpty() || texto.startsWith("--"))) {
                continue;
            }

            atual.append(linha).append('\n');

            if (texto.endsWith(delimitador)) {
                String comando = atual.toString().trim();
                comando = comando.substring(0, comando.length() - delimitador.length()).trim();
                if (!comando.isEmpty()) {
                    comandos.add(comando);
                }
                atual.setLength(0);
            }
        }

        if (!atual.toString().isBlank()) {
            comandos.add(atual.toString().trim());
        }
        return comandos;
    }

    private static String lerRecurso(String caminho) {
        try (InputStream in = DatabaseSetup.class.getResourceAsStream(caminho)) {
            if (in == null) {
                throw new IllegalStateException("Arquivo " + caminho + " não encontrado no classpath.");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler " + caminho + ": " + e.getMessage(), e);
        }
    }
}
