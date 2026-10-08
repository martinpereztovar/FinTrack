package controller;

import exceptions.EntradaInvalidaException;
import exceptions.TransacaoNaoEncontradaException;
import model.Resumo;
import model.TipoTransacao;
import model.Transacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.RepositorioGenerico;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FinTrackerTest {
    private static final LocalDate HOJE = LocalDate.of(2025, 3, 20);

    private FinTracker finTracker;

    @BeforeEach
    void preparar() {
        finTracker = new FinTracker(new RepositorioGenerico<>(), new RepositorioGenerico<>());
    }

    private Transacao adicionar(String desc, String valor, TipoTransacao tipo, LocalDate data) throws EntradaInvalidaException {
        return finTracker.adicionarTransacao(desc, new BigDecimal(valor), tipo, data);
    }

    @Test
    void saldoEhReceitasMenosDespesas() throws EntradaInvalidaException {
        adicionar("Salário", "1000.00", TipoTransacao.RECEITA, HOJE);
        adicionar("Aluguel", "400.50", TipoTransacao.DESPESA, HOJE);

        assertEquals(new BigDecimal("599.50"), finTracker.calcularSaldoTotal());
    }

    @Test
    void saldoNaoPerdePrecisaoComCentavos() throws EntradaInvalidaException {
        adicionar("a", "0.10", TipoTransacao.RECEITA, HOJE);
        adicionar("b", "0.20", TipoTransacao.RECEITA, HOJE);
        adicionar("c", "0.30", TipoTransacao.DESPESA, HOJE);

        assertEquals(0, finTracker.calcularSaldoTotal().signum());
    }

    @Test
    void saldoSemTransacoesEhZero() {
        assertEquals(0, BigDecimal.ZERO.compareTo(finTracker.calcularSaldoTotal()));
    }

    @Test
    void descricaoVaziaEhRejeitada() {
        assertThrows(EntradaInvalidaException.class, () -> adicionar("   ", "10", TipoTransacao.RECEITA, HOJE));
        assertThrows(EntradaInvalidaException.class, () -> adicionar(null, "10", TipoTransacao.RECEITA, HOJE));
    }

    @Test
    void descricaoMuitoLongaEhRejeitada() {
        assertThrows(EntradaInvalidaException.class, () -> adicionar("x".repeat(101), "10", TipoTransacao.RECEITA, HOJE));
    }

    @Test
    void valorZeroNegativoOuNuloEhRejeitado() {
        assertThrows(EntradaInvalidaException.class, () -> adicionar("a", "0", TipoTransacao.RECEITA, HOJE));
        assertThrows(EntradaInvalidaException.class, () -> adicionar("a", "-5", TipoTransacao.RECEITA, HOJE));
        assertThrows(EntradaInvalidaException.class,
                () -> finTracker.adicionarTransacao("a", null, TipoTransacao.RECEITA, HOJE));
    }

    @Test
    void valorAcimaDoLimiteDoBancoEhRejeitado() {
        assertThrows(EntradaInvalidaException.class, () -> adicionar("a", "100000000.00", TipoTransacao.RECEITA, HOJE));
    }

    @Test
    void tipoEDataSaoObrigatorios() {
        assertThrows(EntradaInvalidaException.class,
                () -> finTracker.adicionarTransacao("a", BigDecimal.TEN, null, HOJE));
        assertThrows(EntradaInvalidaException.class,
                () -> finTracker.adicionarTransacao("a", BigDecimal.TEN, TipoTransacao.RECEITA, null));
    }

    @Test
    void observacaoEhGuardadaEAparada() throws Exception {
        Transacao t = finTracker.adicionarTransacao("a", BigDecimal.TEN, TipoTransacao.DESPESA, HOJE, "  parcela 2/5 ");

        assertEquals("parcela 2/5", t.getObservacao());
        assertNull(adicionar("b", "1", TipoTransacao.DESPESA, HOJE).getObservacao());
    }

    @Test
    void observacaoMuitoLongaEhRejeitada() {
        String longa = "x".repeat(FinTracker.TAMANHO_MAXIMO_OBSERVACAO + 1);

        assertThrows(EntradaInvalidaException.class,
                () -> finTracker.adicionarTransacao("a", BigDecimal.TEN, TipoTransacao.DESPESA, HOJE, longa));
    }

    @Test
    void atualizarAlteraEApagaAObservacao() throws Exception {
        Transacao t = finTracker.adicionarTransacao("a", BigDecimal.TEN, TipoTransacao.DESPESA, HOJE, "antes");

        finTracker.atualizarTransacao(t.getId(), "a", BigDecimal.TEN, TipoTransacao.DESPESA, HOJE, "depois");
        assertEquals("depois", finTracker.listarTransacoes().get(0).getObservacao());

        finTracker.atualizarTransacao(t.getId(), "a", BigDecimal.TEN, TipoTransacao.DESPESA, HOJE, "");
        assertNull(finTracker.listarTransacoes().get(0).getObservacao());
    }

    @Test
    void descricaoEhAparada() throws EntradaInvalidaException {
        assertEquals("Café", adicionar("  Café  ", "5", TipoTransacao.DESPESA, HOJE).getDescricao());
    }

    @Test
    void removerTransacaoTiraDaListaEAtualizaSaldo() throws Exception {
        Transacao t = adicionar("a", "50", TipoTransacao.RECEITA, HOJE);

        finTracker.removerTransacao(t.getId());

        assertTrue(finTracker.listarTransacoes().isEmpty());
        assertEquals(0, finTracker.calcularSaldoTotal().signum());
    }

    @Test
    void removerIdInexistenteLancaExcecao() {
        assertThrows(TransacaoNaoEncontradaException.class, () -> finTracker.removerTransacao(99));
    }

    @Test
    void atualizarAlteraOsCampos() throws Exception {
        Transacao t = adicionar("a", "50", TipoTransacao.RECEITA, HOJE);

        finTracker.atualizarTransacao(t.getId(), "b", new BigDecimal("70"), TipoTransacao.DESPESA, HOJE.minusDays(1));

        Transacao atualizada = finTracker.listarTransacoes().get(0);
        assertEquals("b", atualizada.getDescricao());
        assertEquals(new BigDecimal("70.00"), atualizada.getValor());
        assertEquals(TipoTransacao.DESPESA, atualizada.getTipo());
        assertEquals(HOJE.minusDays(1), atualizada.getData());
    }

    @Test
    void atualizarComDadosInvalidosNaoAlteraNada() throws Exception {
        Transacao t = adicionar("a", "50", TipoTransacao.RECEITA, HOJE);

        assertThrows(EntradaInvalidaException.class,
                () -> finTracker.atualizarTransacao(t.getId(), "", BigDecimal.TEN, TipoTransacao.RECEITA, HOJE));
        assertEquals("a", finTracker.listarTransacoes().get(0).getDescricao());
    }

    @Test
    void atualizarIdInexistenteLancaExcecao() {
        assertThrows(TransacaoNaoEncontradaException.class,
                () -> finTracker.atualizarTransacao(99, "a", BigDecimal.TEN, TipoTransacao.RECEITA, HOJE));
    }

    @Test
    void listarFiltraPorTipoEMesEOrdenaDaMaisRecente() throws Exception {
        adicionar("antiga", "1", TipoTransacao.RECEITA, LocalDate.of(2025, 2, 10));
        adicionar("recente", "1", TipoTransacao.RECEITA, LocalDate.of(2025, 3, 15));
        adicionar("gasto", "1", TipoTransacao.DESPESA, LocalDate.of(2025, 3, 5));

        assertEquals("recente", finTracker.listarTransacoes().get(0).getDescricao());
        assertEquals(2, finTracker.listar(TipoTransacao.RECEITA, null).size());
        assertEquals(2, finTracker.listar(null, YearMonth.of(2025, 3)).size());
        List<Transacao> filtrada = finTracker.listar(TipoTransacao.DESPESA, YearMonth.of(2025, 3));
        assertEquals(1, filtrada.size());
        assertEquals("gasto", filtrada.get(0).getDescricao());
    }

    @Test
    void mesesComTransacoesSaoDistintosEDoMaisRecenteParaOMaisAntigo() throws Exception {
        adicionar("a", "1", TipoTransacao.RECEITA, LocalDate.of(2025, 1, 10));
        adicionar("b", "1", TipoTransacao.RECEITA, LocalDate.of(2025, 3, 5));
        adicionar("c", "1", TipoTransacao.RECEITA, LocalDate.of(2025, 3, 25));

        assertEquals(List.of(YearMonth.of(2025, 3), YearMonth.of(2025, 1)), finTracker.mesesComTransacoes());
    }

    @Test
    void resumirSeparaReceitasEDespesas() throws Exception {
        adicionar("a", "100", TipoTransacao.RECEITA, HOJE);
        adicionar("b", "30", TipoTransacao.DESPESA, HOJE);

        Resumo resumo = finTracker.resumir(finTracker.listarTransacoes());

        assertEquals(new BigDecimal("100.00"), resumo.receitas());
        assertEquals(new BigDecimal("30.00"), resumo.despesas());
        assertEquals(new BigDecimal("70.00"), resumo.saldo());
    }

    @Test
    void diaDoMesInvalidoEhRejeitadoNaRecorrencia() {
        assertThrows(EntradaInvalidaException.class,
                () -> finTracker.adicionarTransacaoMensal("a", BigDecimal.TEN, TipoTransacao.RECEITA, HOJE, 0));
        assertThrows(EntradaInvalidaException.class,
                () -> finTracker.adicionarTransacaoMensal("a", BigDecimal.TEN, TipoTransacao.RECEITA, HOJE, 32));
    }

    @Test
    void adicionarRecorrenciaGuardaARegraSemAfetarSaldo() throws Exception {
        finTracker.adicionarTransacaoMensal("Salário", new BigDecimal("3000"), TipoTransacao.RECEITA, HOJE, 5);

        assertEquals(1, finTracker.listarRecorrencias().size());
        assertTrue(finTracker.listarTransacoes().isEmpty());
    }
}
