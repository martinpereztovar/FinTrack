package ui;

import controller.FinTracker;
import exceptions.PersistenciaException;
import exceptions.TransacaoNaoEncontradaException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import model.TransacaoMensal;
import utils.Formatador;

public class RecorrenciasController {
    @FXML private TableView<TransacaoMensal> tabela;
    @FXML private TableColumn<TransacaoMensal, String> colDescricao;
    @FXML private TableColumn<TransacaoMensal, String> colValor;
    @FXML private TableColumn<TransacaoMensal, String> colTipo;
    @FXML private TableColumn<TransacaoMensal, String> colDia;
    @FXML private TableColumn<TransacaoMensal, String> colInicio;
    @FXML private Button btnRemover;

    private FinTracker finTracker;

    @FXML
    private void initialize() {
        colDescricao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescricao()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(Formatador.formatarValor(c.getValue().getValor())));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().getRotulo()));
        colDia.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDiaDoMes())));
        colInicio.setCellValueFactory(c -> new SimpleStringProperty(Formatador.formatarData(c.getValue().getDataInicio())));
        btnRemover.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
    }

    public void init(FinTracker finTracker) {
        this.finTracker = finTracker;
        atualizar();
    }

    private void atualizar() {
        try {
            tabela.setItems(FXCollections.observableArrayList(finTracker.listarRecorrencias()));
        } catch (PersistenciaException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void remover() {
        TransacaoMensal selecionada = tabela.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            return;
        }
        String mensagem = "Remover a recorrência \"" + selecionada.getDescricao()
                + "\"? Os lançamentos já gerados continuam no histórico, mas novos não serão criados.";
        if (!Alertas.confirmar(tabela.getScene().getWindow(), "Confirmar remoção", mensagem)) {
            return;
        }
        try {
            finTracker.removerRecorrencia(selecionada.getId());
        } catch (TransacaoNaoEncontradaException | PersistenciaException e) {
            Alertas.erro(e.getMessage());
        }
        atualizar();
    }

    @FXML
    private void fechar() {
        ((Stage) tabela.getScene().getWindow()).close();
    }
}
