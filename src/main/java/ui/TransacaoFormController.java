package ui;

import controller.FinTracker;
import exceptions.EntradaInvalidaException;
import exceptions.PersistenciaException;
import exceptions.TransacaoNaoEncontradaException;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import model.TipoTransacao;
import model.Transacao;
import utils.Formatador;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransacaoFormController {
    @FXML private Label lblTitulo;
    @FXML private Label lblData;
    @FXML private Label lblErro;
    @FXML private TextField txtDescricao;
    @FXML private TextField txtValor;
    @FXML private TextArea txtObservacao;
    @FXML private RadioButton rbReceita;
    @FXML private RadioButton rbDespesa;
    @FXML private DatePicker dpData;
    @FXML private CheckBox chkRecorrente;
    @FXML private HBox boxRecorrencia;
    @FXML private Spinner<Integer> spnDia;

    private FinTracker finTracker;
    private Transacao existente;

    @FXML
    private void initialize() {
        LocalDate hoje = LocalDate.now();
        dpData.setValue(hoje);
        spnDia.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 31, hoje.getDayOfMonth()));

        boxRecorrencia.visibleProperty().bind(chkRecorrente.selectedProperty());
        boxRecorrencia.managedProperty().bind(chkRecorrente.selectedProperty());
        chkRecorrente.selectedProperty().addListener((obs, antigo, marcado) -> {
            lblData.setText(marcado ? "Início" : "Data");
            sincronizarDia();
        });
        dpData.valueProperty().addListener((obs, antigo, nova) -> sincronizarDia());
    }

    /** @param existente transação a editar, ou nulo para criar uma nova */
    public void init(FinTracker finTracker, Transacao existente) {
        this.finTracker = finTracker;
        this.existente = existente;
        if (existente == null) {
            return;
        }
        lblTitulo.setText("Editar transação");
        txtDescricao.setText(existente.getDescricao());
        txtValor.setText(existente.getValor().toPlainString().replace('.', ','));
        (existente.isReceita() ? rbReceita : rbDespesa).setSelected(true);
        dpData.setValue(existente.getData());
        txtObservacao.setText(existente.getObservacao());
        chkRecorrente.setVisible(false);
        chkRecorrente.setManaged(false);
    }

    private void sincronizarDia() {
        if (chkRecorrente.isSelected() && dpData.getValue() != null) {
            spnDia.getValueFactory().setValue(dpData.getValue().getDayOfMonth());
        }
    }

    @FXML
    private void salvar() {
        lblErro.setText("");
        try {
            String descricao = txtDescricao.getText();
            BigDecimal valor = Formatador.lerValor(txtValor.getText());
            TipoTransacao tipo = rbReceita.isSelected() ? TipoTransacao.RECEITA : TipoTransacao.DESPESA;
            LocalDate data = dpData.getValue();
            String observacao = txtObservacao.getText();

            if (existente != null) {
                finTracker.atualizarTransacao(existente.getId(), descricao, valor, tipo, data, observacao);
            } else if (chkRecorrente.isSelected()) {
                finTracker.adicionarTransacaoMensal(descricao, valor, tipo, data, spnDia.getValue(), observacao);
            } else {
                finTracker.adicionarTransacao(descricao, valor, tipo, data, observacao);
            }
            fechar();
        } catch (EntradaInvalidaException | TransacaoNaoEncontradaException e) {
            lblErro.setText(e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.erro(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        fechar();
    }

    private void fechar() {
        ((Stage) txtDescricao.getScene().getWindow()).close();
    }
}
