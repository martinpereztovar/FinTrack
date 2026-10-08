package model;

import java.time.LocalDate;
import utils.Formatador;

public class Transacao {
    private int id;
    private String descricao;
    private double valor;
    private boolean ehReceita;
    private LocalDate data;

    public Transacao(int id, String descricao, double valor, boolean ehReceita, LocalDate data) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.ehReceita = ehReceita;
        this.data = data;
    }

    public int getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public boolean isEhReceita() {
        return ehReceita;
    }

    public LocalDate getData() {
        return data;
    }

    @Override
    public String toString() {
        String tipo = ehReceita ? "Receita" : "Despesa";
        return String.format("#%d [%s] %s - %s (%s)",
                id, tipo, descricao, Formatador.formatarValor(valor), Formatador.formatarData(data));
    }
}
