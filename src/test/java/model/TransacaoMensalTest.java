package model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class TransacaoMensalTest {

    private TransacaoMensal regra(int dia) {
        return new TransacaoMensal(7, "Salário", new BigDecimal("3000"), TipoTransacao.RECEITA,
                LocalDate.of(2025, 1, 10), dia);
    }

    @Test
    void dataEmUsaODiaConfigurado() {
        assertEquals(LocalDate.of(2025, 3, 15), regra(15).dataEm(YearMonth.of(2025, 3)));
    }

    @Test
    void dia31EmMesCurtoViraUltimoDiaDoMes() {
        assertEquals(LocalDate.of(2025, 2, 28), regra(31).dataEm(YearMonth.of(2025, 2)));
        assertEquals(LocalDate.of(2024, 2, 29), regra(31).dataEm(YearMonth.of(2024, 2)));
        assertEquals(LocalDate.of(2025, 4, 30), regra(31).dataEm(YearMonth.of(2025, 4)));
    }

    @Test
    void ocorrenciaHerdaAObservacaoDaRegra() {
        TransacaoMensal regra = regra(10);
        regra.setObservacao("conta conjunta");

        assertEquals("conta conjunta", regra.gerarOcorrencia(YearMonth.of(2025, 4)).getObservacao());
    }

    @Test
    void gerarOcorrenciaCopiaDadosEApontaParaARegra() {
        Transacao ocorrencia = regra(15).gerarOcorrencia(YearMonth.of(2025, 5));

        assertNull(ocorrencia.getId());
        assertEquals("Salário", ocorrencia.getDescricao());
        assertEquals(new BigDecimal("3000.00"), ocorrencia.getValor());
        assertEquals(TipoTransacao.RECEITA, ocorrencia.getTipo());
        assertEquals(LocalDate.of(2025, 5, 15), ocorrencia.getData());
        assertEquals(7, ocorrencia.getRecorrenciaId());
        assertFalse(ocorrencia instanceof TransacaoMensal);
    }
}
