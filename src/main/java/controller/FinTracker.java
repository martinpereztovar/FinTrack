package controller;

import model.Transacao;
import model.TransacaoMensal;
import exceptions.EntradaInvalidaException;
import exceptions.TransacaoNaoEncontradaException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FinTracker {
    private List<Transacao> transacoes = new ArrayList<>();
    private int proximoId = 1;

    public Transacao adicionarTransacao(String descricao, double valor, boolean ehReceita, LocalDate data)
            throws EntradaInvalidaException {
        validarCampos(descricao, valor);
        Transacao transacao = new Transacao(proximoId++, descricao, valor, ehReceita, data);
        transacoes.add(transacao);
        return transacao;
    }

    public Transacao adicionarTransacaoMensal(String descricao, double valor, boolean ehReceita,
                                               LocalDate data, int diaDoMes) throws EntradaInvalidaException {
        validarCampos(descricao, valor);
        Transacao transacao = new TransacaoMensal(proximoId++, descricao, valor, ehReceita, data, diaDoMes);
        transacoes.add(transacao);
        return transacao;
    }

    public List<Transacao> listarTransacoes() {
        return transacoes;
    }

    public List<Transacao> listarPorTipo(boolean ehReceita) {
        List<Transacao> filtradas = new ArrayList<>();
        for (Transacao t : transacoes) {
            if (t.isEhReceita() == ehReceita) {
                filtradas.add(t);
            }
        }
        return filtradas;
    }

    public void removerTransacao(int id) throws TransacaoNaoEncontradaException {
        Transacao transacao = buscarPorId(id);
        transacoes.remove(transacao);
    }

    public double calcularSaldoTotal() {
        double saldo = 0;
        for (Transacao t : transacoes) {
            saldo += t.isEhReceita() ? t.getValor() : -t.getValor();
        }
        return saldo;
    }

    private Transacao buscarPorId(int id) throws TransacaoNaoEncontradaException {
        for (Transacao t : transacoes) {
            if (t.getId() == id) {
                return t;
            }
        }
        throw new TransacaoNaoEncontradaException("Transação com ID " + id + " não encontrada.");
    }

    private void validarCampos(String descricao, double valor) throws EntradaInvalidaException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new EntradaInvalidaException("A descrição não pode ser vazia.");
        }
        if (valor <= 0) {
            throw new EntradaInvalidaException("O valor deve ser maior que zero.");
        }
    }
}
