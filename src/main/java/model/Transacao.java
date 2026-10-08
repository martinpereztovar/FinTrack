package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;
import utils.Formatador;

public class Transacao implements Entidade {
    private Integer id;
    private String descricao;
    private BigDecimal valor;
    private TipoTransacao tipo;
    private LocalDate data;
    private Integer recorrenciaId;
    private String observacao;

    public Transacao(Integer id, String descricao, BigDecimal valor, TipoTransacao tipo, LocalDate data) {
        this(id, descricao, valor, tipo, data, null);
    }

    public Transacao(Integer id, String descricao, BigDecimal valor, TipoTransacao tipo, LocalDate data,
                     Integer recorrenciaId) {
        this(id, descricao, valor, tipo, data, recorrenciaId, null);
    }

    public Transacao(Integer id, String descricao, BigDecimal valor, TipoTransacao tipo, LocalDate data,
                     Integer recorrenciaId, String observacao) {
        this.id = id;
        this.descricao = descricao;
        this.valor = normalizar(valor);
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.data = Objects.requireNonNull(data, "data");
        this.recorrenciaId = recorrenciaId;
        setObservacao(observacao);
    }

    private static BigDecimal normalizar(BigDecimal valor) {
        return Objects.requireNonNull(valor, "valor").setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = normalizar(valor);
    }

    public TipoTransacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoTransacao tipo) {
        this.tipo = Objects.requireNonNull(tipo, "tipo");
    }

    public boolean isReceita() {
        return tipo == TipoTransacao.RECEITA;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = Objects.requireNonNull(data, "data");
    }

    public Integer getRecorrenciaId() {
        return recorrenciaId;
    }

    public String getObservacao() {
        return observacao;
    }

    /** Texto vazio ou só com espaços vira nulo (sem observação). */
    public void setObservacao(String observacao) {
        this.observacao = observacao == null || observacao.isBlank() ? null : observacao.trim();
    }

    public boolean isGeradaPorRecorrencia() {
        return recorrenciaId != null;
    }

    @Override
    public String toString() {
        return String.format("#%s [%s] %s - %s (%s)",
                id, tipo.getRotulo(), descricao, Formatador.formatarValor(valor), Formatador.formatarData(data));
    }
}
