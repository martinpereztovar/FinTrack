package controller;

import exceptions.EntradaInvalidaException;
import model.TipoTransacao;
import model.Transacao;
import model.TransacaoMensal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import repository.RepositorioGenerico;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GeracaoRecorrenciaTest {
    private FinTracker finTracker;

    @BeforeEach
    void preparar() {
        finTracker = new FinTracker(new RepositorioGenerico<>(), new RepositorioGenerico<>());
    }

    private TransacaoMensal regra(LocalDate inicio, int dia) throws EntradaInvalidaException {
        return finTracker.adicionarTransacaoMensal("Salário", new BigDecimal("1000"), TipoTransacao.RECEITA, inicio, dia);
    }

    @Test
    void geraUmaTransacaoPorMesDesdeOInicio() throws Exception {
        regra(LocalDate.of(2025, 1, 5), 5);

        int criadas = finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 3, 20));

        assertEquals(3, criadas);
        List<Transacao> lista = finTracker.listarTransacoes();
        assertEquals(LocalDate.of(2025, 3, 5), lista.get(0).getData());
        assertEquals(LocalDate.of(2025, 1, 5), lista.get(2).getData());
        assertEquals(new BigDecimal("3000.00"), finTracker.calcularSaldoTotal());
    }

    @Test
    void ocorrenciasGeradasCopiamAObservacaoDaRegra() throws Exception {
        finTracker.adicionarTransacaoMensal("Netflix", new BigDecimal("40"), TipoTransacao.DESPESA,
                LocalDate.of(2025, 3, 1), 1, "plano família");

        finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 3, 20));

        assertEquals("plano família", finTracker.listarTransacoes().get(0).getObservacao());
    }

    @Test
    void ocorrenciasApontamParaARegra() throws Exception {
        TransacaoMensal regra = regra(LocalDate.of(2025, 3, 1), 1);

        finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 3, 20));

        assertEquals(regra.getId(), finTracker.listarTransacoes().get(0).getRecorrenciaId());
    }

    @Test
    void chamarDeNovoNaoDuplica() throws Exception {
        regra(LocalDate.of(2025, 1, 5), 5);
        LocalDate hoje = LocalDate.of(2025, 3, 20);

        finTracker.gerarOcorrenciasPendentes(hoje);
        int segunda = finTracker.gerarOcorrenciasPendentes(hoje);

        assertEquals(0, segunda);
        assertEquals(3, finTracker.listarTransacoes().size());
    }

    @Test
    void mesesNovosSaoGeradosEmChamadasPosteriores() throws Exception {
        regra(LocalDate.of(2025, 1, 5), 5);
        finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 2, 10));

        int criadas = finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 4, 10));

        assertEquals(2, criadas);
        assertEquals(4, finTracker.listarTransacoes().size());
    }

    @Test
    void naoGeraOcorrenciaDeDiaQueAindaNaoChegou() throws Exception {
        regra(LocalDate.of(2025, 3, 1), 25);

        assertEquals(0, finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 3, 20)));
        assertEquals(1, finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 3, 25)));
    }

    @Test
    void geraNoProprioDiaDoVencimento() throws Exception {
        regra(LocalDate.of(2025, 3, 1), 20);

        assertEquals(1, finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 3, 20)));
    }

    @Test
    void iniciarDepoisDoDiaDoMesPulaOPrimeiroMes() throws Exception {
        regra(LocalDate.of(2025, 1, 20), 5);

        finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 3, 20));

        List<Transacao> lista = finTracker.listarTransacoes();
        assertEquals(2, lista.size());
        assertEquals(LocalDate.of(2025, 2, 5), lista.get(1).getData());
    }

    @Test
    void dia31UsaOUltimoDiaDosMesesCurtos() throws Exception {
        regra(LocalDate.of(2025, 1, 31), 31);

        finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 4, 30));

        List<LocalDate> datas = finTracker.listarTransacoes().stream().map(Transacao::getData).toList();
        assertEquals(List.of(LocalDate.of(2025, 4, 30), LocalDate.of(2025, 3, 31),
                LocalDate.of(2025, 2, 28), LocalDate.of(2025, 1, 31)), datas);
    }

    @Test
    void inicioNoFuturoNaoGeraNada() throws Exception {
        regra(LocalDate.of(2025, 6, 1), 1);

        assertEquals(0, finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 3, 20)));
        assertTrue(finTracker.listarTransacoes().isEmpty());
    }

    @Test
    void regraGuardaOUltimoMesProcessado() throws Exception {
        regra(LocalDate.of(2025, 1, 5), 5);

        finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 3, 20));

        assertEquals(YearMonth.of(2025, 3), finTracker.listarRecorrencias().get(0).getGeradoAte());
    }

    @Test
    void ocorrenciaApagadaPeloUsuarioNaoVolta() throws Exception {
        regra(LocalDate.of(2025, 1, 5), 5);
        LocalDate hoje = LocalDate.of(2025, 3, 20);
        finTracker.gerarOcorrenciasPendentes(hoje);
        finTracker.removerTransacao(finTracker.listarTransacoes().get(0).getId());

        finTracker.gerarOcorrenciasPendentes(hoje);

        assertEquals(2, finTracker.listarTransacoes().size());
    }

    @Test
    void removerARegraPreservaOHistoricoEPara() throws Exception {
        TransacaoMensal regra = regra(LocalDate.of(2025, 1, 5), 5);
        finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 2, 10));

        finTracker.removerRecorrencia(regra.getId());
        int criadas = finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 5, 10));

        assertEquals(0, criadas);
        assertEquals(2, finTracker.listarTransacoes().size());
    }

    @Test
    void variasRegrasSaoProcessadasIndependentemente() throws Exception {
        regra(LocalDate.of(2025, 1, 5), 5);
        finTracker.adicionarTransacaoMensal("Aluguel", new BigDecimal("500"), TipoTransacao.DESPESA,
                LocalDate.of(2025, 2, 10), 10);

        int criadas = finTracker.gerarOcorrenciasPendentes(LocalDate.of(2025, 3, 20));

        assertEquals(5, criadas);
        assertEquals(new BigDecimal("2000.00"), finTracker.calcularSaldoTotal());
    }
}
