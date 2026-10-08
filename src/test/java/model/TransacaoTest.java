package model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TransacaoTest {

    @Test
    void valorEhNormalizadoParaDuasCasas() {
        Transacao t = new Transacao(1, "Teste", new BigDecimal("10.005"), TipoTransacao.RECEITA, LocalDate.of(2025, 1, 1));

        assertEquals(new BigDecimal("10.01"), t.getValor());
    }

    @Test
    void isReceitaDependeDoTipo() {
        LocalDate data = LocalDate.of(2025, 1, 1);

        assertTrue(new Transacao(1, "a", BigDecimal.TEN, TipoTransacao.RECEITA, data).isReceita());
        assertFalse(new Transacao(2, "b", BigDecimal.TEN, TipoTransacao.DESPESA, data).isReceita());
    }

    @Test
    void camposObrigatoriosNaoAceitamNulo() {
        LocalDate data = LocalDate.of(2025, 1, 1);

        assertThrows(NullPointerException.class, () -> new Transacao(1, "a", null, TipoTransacao.RECEITA, data));
        assertThrows(NullPointerException.class, () -> new Transacao(1, "a", BigDecimal.TEN, null, data));
        assertThrows(NullPointerException.class, () -> new Transacao(1, "a", BigDecimal.TEN, TipoTransacao.RECEITA, null));
    }

    @Test
    void toStringFormataValorEData() {
        Transacao t = new Transacao(3, "Mercado", new BigDecimal("1234.5"), TipoTransacao.DESPESA, LocalDate.of(2025, 3, 7));

        assertEquals("#3 [Despesa] Mercado - R$ 1.234,50 (07/03/2025)", t.toString());
    }

    @Test
    void observacaoVaziaOuSoComEspacosViraNula() {
        Transacao t = new Transacao(1, "a", BigDecimal.TEN, TipoTransacao.RECEITA, LocalDate.of(2025, 1, 1),
                null, "   ");

        assertNull(t.getObservacao());
        t.setObservacao("  paguei no cartão  ");
        assertEquals("paguei no cartão", t.getObservacao());
        t.setObservacao("");
        assertNull(t.getObservacao());
    }

    @Test
    void transacaoComRecorrenciaIdEhMarcadaComoGerada() {
        Transacao t = new Transacao(1, "a", BigDecimal.TEN, TipoTransacao.RECEITA, LocalDate.of(2025, 1, 1), 5);

        assertTrue(t.isGeradaPorRecorrencia());
        assertEquals(5, t.getRecorrenciaId());
    }
}
