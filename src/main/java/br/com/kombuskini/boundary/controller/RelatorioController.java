package br.com.kombuskini.boundary.controller;

import br.com.kombuskini.control.RelatorioControl;
import br.com.kombuskini.util.AlertHelper;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;

public class RelatorioController {

    private final RelatorioControl relatorioControl;
    private final RelatorioBoundary boundary;
    private Stage janela;

    // Período do último relatório gerado (usado no nome do arquivo)
    private LocalDate inicioGerado;
    private LocalDate fimGerado;

    public RelatorioController(RelatorioControl relatorioControl) {
        this.relatorioControl = relatorioControl;
        this.boundary = new RelatorioBoundary();
        configurarEventos();
    }

    /*
     * Abre a janela do relatório. Chamado pelo botão da tela de vendas.
     */
    public void abrir(Window dono) {
        if (janela == null) {
            janela = new Stage();
            janela.setTitle("Relatório de Vendas");
            janela.initOwner(dono);
            janela.setScene(new Scene(boundary, 820, 600));
        }
        janela.show();
        janela.toFront();
    }

    private void configurarEventos() {
        boundary.getBtnGerar().setOnAction(e -> {
            try {
                LocalDate inicio = boundary.getDtInicio().getValue();
                LocalDate fim = boundary.getDtFim().getValue();
                String texto = relatorioControl.gerarRelatorioVendas(inicio, fim);
                inicioGerado = inicio;
                fimGerado = fim;
                boundary.mostrarRelatorio(texto);
            } catch (Exception ex) {
                boundary.limparRelatorio();
                AlertHelper.showError("Erro", "Erro ao gerar relatório", ex.getMessage());
            }
        });

        // Mudou o período: o preview deixa de valer até gerar de novo
        boundary.getDtInicio().valueProperty().addListener((obs, antigo, novo) -> boundary.limparRelatorio());
        boundary.getDtFim().valueProperty().addListener((obs, antigo, novo) -> boundary.limparRelatorio());

        boundary.getBtnBaixarTxt().setOnAction(e -> baixarTxt());
    }

    private void baixarTxt() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Salvar relatório");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo de texto (*.txt)", "*.txt"));
        chooser.setInitialFileName(relatorioControl.nomeArquivo(inicioGerado, fimGerado));

        File arquivo = chooser.showSaveDialog(janela);
        if (arquivo == null) {
            return; // usuário cancelou
        }

        try {
            Files.writeString(arquivo.toPath(), boundary.getTxtPreview().getText(), StandardCharsets.UTF_8);
            AlertHelper.showInfo("Sucesso", null, "Relatório salvo em:\n" + arquivo.getAbsolutePath());
        } catch (IOException ex) {
            AlertHelper.showError("Erro", "Erro ao salvar o arquivo", ex.getMessage());
        }
    }
}
