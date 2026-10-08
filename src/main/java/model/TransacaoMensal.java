package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Regra de recorrência: a cada mês gera uma {@link Transacao} real no dia configurado.
 * A data herdada de Transacao é a data de início da recorrência.
 */
public class TransacaoMensal extends Transacao {
    private int diaDoMes;
    private YearMonth geradoAte;

    public TransacaoMensal(Integer id, String descricao, BigDecimal valor, TipoTransacao tipo,
                           LocalDate dataInicio, int diaDoMes) {
        super(id, descricao, valor, tipo, dataInicio);
        this.diaDoMes = diaDoMes;
    }

    public int getDiaDoMes() {
        return diaDoMes;
    }

    public void setDiaDoMes(int diaDoMes) {
        this.diaDoMes = diaDoMes;
    }

    /** Último mês já processado pela geração automática; nulo se ainda não gerou nada. */
    public YearMonth getGeradoAte() {
        return geradoAte;
    }

    public void setGeradoAte(YearMonth geradoAte) {
        this.geradoAte = geradoAte;
    }

    public LocalDate getDataInicio() {
        return getData();
    }

    /** Dia configurado no mês informado; meses mais curtos usam o último dia (ex.: 31 vira 28/02). */
    public LocalDate dataEm(YearMonth mes) {
        return mes.atDay(Math.min(diaDoMes, mes.lengthOfMonth()));
    }

    public Transacao gerarOcorrencia(YearMonth mes) {
        return new Transacao(null, getDescricao(), getValor(), getTipo(), dataEm(mes), getId(), getObservacao());
    }

    @Override
    public String toString() {
        return super.toString() + " (recorrente todo dia " + diaDoMes + ")";
    }
}
