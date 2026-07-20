package model;

import java.time.LocalDate;

public class TransacaoMensal extends Transacao {
    private int diaDoMes;

    public TransacaoMensal(int id, String descricao, double valor, boolean ehReceita, LocalDate data, int diaDoMes) {
        super(id, descricao, valor, ehReceita, data);
        this.diaDoMes = diaDoMes;
    }

    public int getDiaDoMes() {
        return diaDoMes;
    }

    @Override
    public String toString() {
        return super.toString() + " (recorrente todo dia " + diaDoMes + ")";
    }
}
