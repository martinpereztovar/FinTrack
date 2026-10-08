package ui;

import controller.FinTracker;
import exceptions.PersistenciaException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Resumo;
import model.Transacao;
import utils.Formatador;

import java.time.YearMonth;
import java.util.List;

public class RelatorioController {
    @FXML private ComboBox<String> cmbMes;
    @FXML private Label lblReceitas;
    @FXML private Label lblDespesas;
    @FXML private Label lblSaldo;
    @FXML private Label lblVazio;
    @FXML private PieChart grafico;

    private FinTracker finTracker;
    private boolean atualizando;

    @FXML
    private void initialize() {
        cmbMes.valueProperty().addListener((obs, antigo, novo) -> {
            if (finTracker != null && !atualizando) {
                atualizar();
            }
        });
    }

    /** @param mesInicial mês pré-selecionado, ou nulo para todo o período */
    public void init(FinTracker finTracker, YearMonth mesInicial) {
        this.finTracker = finTracker;
        atualizando = true;
        FiltroMes.preencher(cmbMes, finTracker.mesesComTransacoes());
        if (mesInicial != null && cmbMes.getItems().contains(Formatador.formatarMes(mesInicial))) {
            cmbMes.setValue(Formatador.formatarMes(mesInicial));
        }
        atualizando = false;
        atualizar();
    }

    private void atualizar() {
        try {
            List<Transacao> lista = finTracker.listar(null, FiltroMes.selecionado(cmbMes));
            Resumo resumo = finTracker.resumir(lista);

            lblReceitas.setText(Formatador.formatarValor(resumo.receitas()));
            lblDespesas.setText(Formatador.formatarValor(resumo.despesas()));
            lblSaldo.setText(Formatador.formatarValor(resumo.saldo()));
            lblSaldo.getStyleClass().removeAll("positivo", "negativo");
            if (resumo.saldo().signum() != 0) {
                lblSaldo.getStyleClass().add(resumo.saldo().signum() > 0 ? "positivo" : "negativo");
            }

            grafico.setData(FXCollections.observableArrayList(
                    new PieChart.Data("Receitas", resumo.receitas().doubleValue()),
                    new PieChart.Data("Despesas", resumo.despesas().doubleValue())));
            lblVazio.setVisible(lista.isEmpty());
            lblVazio.setManaged(lista.isEmpty());
        } catch (PersistenciaException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void fechar() {
        ((Stage) cmbMes.getScene().getWindow()).close();
    }
}
