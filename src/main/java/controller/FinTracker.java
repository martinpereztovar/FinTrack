package controller;

import model.Resumo;
import model.TipoTransacao;
import model.Transacao;
import model.TransacaoMensal;
import exceptions.EntradaInvalidaException;
import exceptions.TransacaoNaoEncontradaException;
import repository.Repositorio;
import utils.Colecoes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class FinTracker {
    private static final BigDecimal VALOR_MAXIMO = new BigDecimal("99999999.99");
    private static final int TAMANHO_MAXIMO_DESCRICAO = 100;
    public static final int TAMANHO_MAXIMO_OBSERVACAO = 500;

    private final Repositorio<Transacao> transacoes;
    private final Repositorio<TransacaoMensal> recorrencias;

    public FinTracker(Repositorio<Transacao> transacoes, Repositorio<TransacaoMensal> recorrencias) {
        this.transacoes = transacoes;
        this.recorrencias = recorrencias;
    }

    public Transacao adicionarTransacao(String descricao, BigDecimal valor, TipoTransacao tipo, LocalDate data)
            throws EntradaInvalidaException {
        return adicionarTransacao(descricao, valor, tipo, data, null);
    }

    public Transacao adicionarTransacao(String descricao, BigDecimal valor, TipoTransacao tipo, LocalDate data,
                                        String observacao) throws EntradaInvalidaException {
        validarCampos(descricao, valor, tipo, data, observacao);
        return transacoes.adicionar(new Transacao(null, descricao.trim(), valor, tipo, data, null, observacao));
    }

    public Transacao atualizarTransacao(int id, String descricao, BigDecimal valor, TipoTransacao tipo,
                                        LocalDate data) throws EntradaInvalidaException, TransacaoNaoEncontradaException {
        return atualizarTransacao(id, descricao, valor, tipo, data, null);
    }

    public Transacao atualizarTransacao(int id, String descricao, BigDecimal valor, TipoTransacao tipo,
                                        LocalDate data, String observacao)
            throws EntradaInvalidaException, TransacaoNaoEncontradaException {
        validarCampos(descricao, valor, tipo, data, observacao);
        Transacao transacao = transacoes.buscarPorId(id).orElseThrow(() -> naoEncontrada(id));
        transacao.setDescricao(descricao.trim());
        transacao.setValor(valor);
        transacao.setTipo(tipo);
        transacao.setData(data);
        transacao.setObservacao(observacao);
        transacoes.atualizar(transacao);
        return transacao;
    }

    public TransacaoMensal adicionarTransacaoMensal(String descricao, BigDecimal valor, TipoTransacao tipo,
                                                    LocalDate dataInicio, int diaDoMes) throws EntradaInvalidaException {
        return adicionarTransacaoMensal(descricao, valor, tipo, dataInicio, diaDoMes, null);
    }

    public TransacaoMensal adicionarTransacaoMensal(String descricao, BigDecimal valor, TipoTransacao tipo,
                                                    LocalDate dataInicio, int diaDoMes, String observacao)
            throws EntradaInvalidaException {
        validarCampos(descricao, valor, tipo, dataInicio, observacao);
        if (diaDoMes < 1 || diaDoMes > 31) {
            throw new EntradaInvalidaException("O dia do mês deve estar entre 1 e 31.");
        }
        TransacaoMensal regra = new TransacaoMensal(null, descricao.trim(), valor, tipo, dataInicio, diaDoMes);
        regra.setObservacao(observacao);
        return recorrencias.adicionar(regra);
    }

    public void removerTransacao(int id) throws TransacaoNaoEncontradaException {
        transacoes.remover(id);
    }

    public void removerRecorrencia(int id) throws TransacaoNaoEncontradaException {
        recorrencias.remover(id);
    }

    public List<Transacao> listarTransacoes() {
        return listar(null, null);
    }

    /** Lista da mais recente para a mais antiga; tipo e mes nulos significam "sem filtro". */
    public List<Transacao> listar(TipoTransacao tipo, YearMonth mes) {
        List<Transacao> filtradas = Colecoes.filtrar(transacoes.listarTodos(),
                t -> (tipo == null || t.getTipo() == tipo) && (mes == null || YearMonth.from(t.getData()).equals(mes)));
        filtradas.sort(Comparator.comparing(Transacao::getData).thenComparing(Transacao::getId).reversed());
        return filtradas;
    }

    /** Meses que possuem transações, do mais recente para o mais antigo. */
    public List<YearMonth> mesesComTransacoes() {
        return transacoes.listarTodos().stream()
                .map(t -> YearMonth.from(t.getData()))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();
    }

    public List<TransacaoMensal> listarRecorrencias() {
        return recorrencias.listarTodos();
    }

    public Resumo resumir(Collection<? extends Transacao> lista) {
        BigDecimal receitas = Colecoes.somar(Colecoes.filtrar(lista, Transacao::isReceita), Transacao::getValor);
        BigDecimal despesas = Colecoes.somar(Colecoes.filtrar(lista, t -> !t.isReceita()), Transacao::getValor);
        return new Resumo(receitas, despesas);
    }

    public BigDecimal calcularSaldoTotal() {
        return resumir(transacoes.listarTodos()).saldo();
    }

    /**
     * Cria as transações reais das recorrências para cada mês ainda não processado, até a data informada.
     * Cada regra guarda o último mês processado, então chamar várias vezes não duplica lançamentos
     * e lançamentos apagados pelo usuário não voltam.
     *
     * @return quantidade de transações criadas
     */
    public int gerarOcorrenciasPendentes(LocalDate hoje) {
        YearMonth mesAtual = YearMonth.from(hoje);
        List<Transacao> novas = new ArrayList<>();
        List<TransacaoMensal> regrasAtualizadas = new ArrayList<>();

        for (TransacaoMensal regra : recorrencias.listarTodos()) {
            YearMonth ultimoProcessado = regra.getGeradoAte();
            YearMonth mes = ultimoProcessado == null ? YearMonth.from(regra.getDataInicio()) : ultimoProcessado.plusMonths(1);

            for (; !mes.isAfter(mesAtual); mes = mes.plusMonths(1)) {
                LocalDate data = regra.dataEm(mes);
                if (data.isAfter(hoje)) {
                    break;
                }
                if (!data.isBefore(regra.getDataInicio())) {
                    novas.add(regra.gerarOcorrencia(mes));
                }
                ultimoProcessado = mes;
            }

            if (!Objects.equals(ultimoProcessado, regra.getGeradoAte())) {
                regra.setGeradoAte(ultimoProcessado);
                regrasAtualizadas.add(regra);
            }
        }

        transacoes.adicionarTodos(novas);
        for (TransacaoMensal regra : regrasAtualizadas) {
            try {
                recorrencias.atualizar(regra);
            } catch (TransacaoNaoEncontradaException e) {
                throw new IllegalStateException("Recorrência removida durante a geração.", e);
            }
        }
        return novas.size();
    }

    private TransacaoNaoEncontradaException naoEncontrada(int id) {
        return new TransacaoNaoEncontradaException("Transação com ID " + id + " não encontrada.");
    }

    private void validarCampos(String descricao, BigDecimal valor, TipoTransacao tipo, LocalDate data,
                               String observacao) throws EntradaInvalidaException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new EntradaInvalidaException("A descrição não pode ser vazia.");
        }
        if (descricao.trim().length() > TAMANHO_MAXIMO_DESCRICAO) {
            throw new EntradaInvalidaException("A descrição deve ter no máximo " + TAMANHO_MAXIMO_DESCRICAO + " caracteres.");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new EntradaInvalidaException("O valor deve ser maior que zero.");
        }
        if (valor.compareTo(VALOR_MAXIMO) > 0) {
            throw new EntradaInvalidaException("O valor máximo permitido é " + VALOR_MAXIMO + ".");
        }
        if (tipo == null) {
            throw new EntradaInvalidaException("Informe se é receita ou despesa.");
        }
        if (data == null) {
            throw new EntradaInvalidaException("A data é obrigatória.");
        }
        if (observacao != null && observacao.trim().length() > TAMANHO_MAXIMO_OBSERVACAO) {
            throw new EntradaInvalidaException("A observação deve ter no máximo " + TAMANHO_MAXIMO_OBSERVACAO + " caracteres.");
        }
    }
}
