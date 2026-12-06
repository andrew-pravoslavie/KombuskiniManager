package br.com.kombuskini.boundary.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.time.LocalDate;

public class RelatorioBoundary extends BorderPane {

    private final DatePicker dtInicio = new DatePicker(LocalDate.now().withDayOfMonth(1));
    private final DatePicker dtFim = new DatePicker(LocalDate.now());
    private final Button btnGerar = new Button("Gerar Relatório");
    private final Button btnBaixarTxt = new Button("Baixar TXT");
    private final TextArea txtPreview = new TextArea();

    public RelatorioBoundary() {
        setPadding(new Insets(15));

        // Topo: título e filtros
        Label lblTitulo = new Label("Relatório de Vendas por Período");
        lblTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        HBox filtros = new HBox(10,
                new Label("De:"), dtInicio,
                new Label("Até:"), dtFim,
                btnGerar);
        filtros.setAlignment(Pos.CENTER_LEFT);

        Label lblInfo = new Label("Considera apenas pedidos ENVIADOS e FINALIZADOS.");
        lblInfo.setStyle("-fx-text-fill: #666666;");

        VBox topo = new VBox(8, lblTitulo, filtros, lblInfo);
        topo.setPadding(new Insets(0, 0, 10, 0));
        setTop(topo);

        // Centro: pré-visualização do arquivo
        txtPreview.setEditable(false);
        txtPreview.setFont(Font.font("Monospaced", 13));
        txtPreview.setPromptText("Escolha o período e clique em \"Gerar Relatório\".");
        setCenter(txtPreview);

        // Rodapé: download
        btnBaixarTxt.setDisable(true);
        HBox rodape = new HBox(btnBaixarTxt);
        rodape.setAlignment(Pos.CENTER_RIGHT);
        rodape.setPadding(new Insets(10, 0, 0, 0));
        setBottom(rodape);
    }

    public DatePicker getDtInicio() {
        return dtInicio;
    }

    public DatePicker getDtFim() {
        return dtFim;
    }

    public Button getBtnGerar() {
        return btnGerar;
    }

    public Button getBtnBaixarTxt() {
        return btnBaixarTxt;
    }

    public TextArea getTxtPreview() {
        return txtPreview;
    }

    public void mostrarRelatorio(String texto) {
        txtPreview.setText(texto);
        btnBaixarTxt.setDisable(false);
    }

    public void limparRelatorio() {
        txtPreview.clear();
        btnBaixarTxt.setDisable(true);
    }
}
