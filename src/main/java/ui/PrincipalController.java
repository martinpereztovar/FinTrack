package ui;

import controller.FinTracker;
import exceptions.PersistenciaException;
import exceptions.TransacaoNaoEncontradaException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import model.Resumo;
import model.TipoTransacao;
import model.Transacao;
import utils.Formatador;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class PrincipalController {
    private static final String TODOS_TIPOS = "Todos";
    private static final String SO_RECEITAS = "Receitas";
    private static final String SO_DESPESAS = "Despesas";

    @FXML private TableView<Transacao> tabela;
    @FXML private TableColumn<Transacao, String> colData;
    @FXML private TableColumn<Transacao, String> colDescricao;
    @FXML private TableColumn<Transacao, String> colValor;
    @FXML private TableColumn<Transacao, String> colTipo;
    @FXML private TableColumn<Transacao, String> colOrigem;
    @FXML private TableColumn<Transacao, String> colObservacao;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbMes;
    @FXML private Label lblSaldo;
    @FXML private Label lblFiltrado;
    @FXML private Button btnEditar;
    @FXML private Button btnRemover;

    private FinTracker finTracker;
    private boolean atualizando;

    @FXML
    private void initialize() {
        colData.setCellValueFactory(c -> new SimpleStringProperty(Formatador.formatarData(c.getValue().getData())));
        colDescricao.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescricao()));
        colValor.setCellValueFactory(c -> new SimpleStringProperty(Formatador.formatarValor(c.getValue().getValor())));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().getRotulo()));
        colOrigem.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isGeradaPorRecorrencia() ? "Recorrente" : "Avulsa"));
        colObservacao.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getObservacao() == null ? "" : c.getValue().getObservacao().replaceAll("\\s+", " ")));
        colValor.setCellFactory(coluna -> new TableCell<>() {
            @Override
            protected void updateItem(String texto, boolean vazio) {
                super.updateItem(texto, vazio);
                getStyleClass().removeAll("receita", "despesa");
                setText(vazio ? null : texto);
                if (!vazio && getTableRow() != null && getTableRow().getItem() != null) {
                    getStyleClass().add(getTableRow().getItem().isReceita() ? "receita" : "despesa");
                }
            }
        });

        tabela.setRowFactory(tv -> {
            TableRow<Transacao> linha = new TableRow<>();
            linha.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !linha.isEmpty()) {
                    editarTransacao();
                }
            });
            return linha;
        });
        btnEditar.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        btnRemover.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());

        cmbTipo.getItems().setAll(TODOS_TIPOS, SO_RECEITAS, SO_DESPESAS);
        cmbTipo.setValue(TODOS_TIPOS);
        cmbTipo.setOnAction(evento -> atualizarSePossivel());
        cmbMes.setOnAction(evento -> atualizarSePossivel());
    }

    public void init(FinTracker finTracker) {
        this.finTracker = finTracker;
        atualizar();
    }

    private void atualizarSePossivel() {
        if (finTracker != null && !atualizando) {
            atualizar();
        }
    }

    private void atualizar() {
        try {
            finTracker.gerarOcorrenciasPendentes(LocalDate.now());

            atualizando = true;
            FiltroMes.preencher(cmbMes, finTracker.mesesComTransacoes());
            atualizando = false;

            List<Transacao> lista = finTracker.listar(tipoSelecionado(), FiltroMes.selecionado(cmbMes));
            tabela.setItems(FXCollections.observableArrayList(lista));

            mostrarSaldo(finTracker.calcularSaldoTotal());
            Resumo resumo = finTracker.resumir(lista);
            lblFiltrado.setText(String.format("%d transações exibidas  |  Receitas %s  |  Despesas %s",
                    lista.size(), Formatador.formatarValor(resumo.receitas()),
                    Formatador.formatarValor(resumo.despesas())));
        } catch (PersistenciaException e) {
            atualizando = false;
            Alertas.erro(e.getMessage());
        }
    }

    private void mostrarSaldo(BigDecimal saldo) {
        lblSaldo.setText(Formatador.formatarValor(saldo));
        lblSaldo.getStyleClass().removeAll("positivo", "negativo");
        if (saldo.signum() != 0) {
            lblSaldo.getStyleClass().add(saldo.signum() > 0 ? "positivo" : "negativo");
        }
    }

    private TipoTransacao tipoSelecionado() {
        String valor = cmbTipo.getValue();
        if (SO_RECEITAS.equals(valor)) {
            return TipoTransacao.RECEITA;
        }
        return SO_DESPESAS.equals(valor) ? TipoTransacao.DESPESA : null;
    }

    @FXML
    private void novaTransacao() {
        abrirFormulario("Nova transação", null);
    }

    @FXML
    private void editarTransacao() {
        Transacao selecionada = tabela.getSelectionModel().getSelectedItem();
        if (selecionada != null) {
            abrirFormulario("Editar transação", selecionada);
        }
    }

    private void abrirFormulario(String titulo, Transacao existente) {
        Navegacao.<TransacaoFormController>abrirModal("/fxml/transacao-form.fxml", titulo,
                tabela.getScene().getWindow(), c -> c.init(finTracker, existente));
        atualizar();
    }

    @FXML
    private void removerTransacao() {
        Transacao selecionada = tabela.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            return;
        }
        String mensagem = "Remover \"" + selecionada.getDescricao() + "\" ("
                + Formatador.formatarValor(selecionada.getValor()) + ")? Esta ação não pode ser desfeita.";
        if (!Alertas.confirmar(tabela.getScene().getWindow(), "Confirmar remoção", mensagem)) {
            return;
        }
        try {
            finTracker.removerTransacao(selecionada.getId());
        } catch (TransacaoNaoEncontradaException e) {
            Alertas.erro(e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.erro(e.getMessage());
        }
        atualizar();
    }

    @FXML
    private void abrirRecorrencias() {
        Navegacao.<RecorrenciasController>abrirModal("/fxml/recorrencias.fxml", "Recorrências",
                tabela.getScene().getWindow(), c -> c.init(finTracker));
        atualizar();
    }

    @FXML
    private void abrirRelatorio() {
        Navegacao.<RelatorioController>abrirModal("/fxml/relatorio.fxml", "Relatório",
                tabela.getScene().getWindow(), c -> c.init(finTracker, FiltroMes.selecionado(cmbMes)));
    }
}
