package utils;

import exceptions.EntradaInvalidaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class FormatadorTest {

    @Test
    void lerValorAceitaPontoVirgulaEMilhar() throws EntradaInvalidaException {
        assertEquals(new BigDecimal("1234.56"), Formatador.lerValor("1234.56"));
        assertEquals(new BigDecimal("1234.56"), Formatador.lerValor("1234,56"));
        assertEquals(new BigDecimal("1234.56"), Formatador.lerValor("1.234,56"));
        assertEquals(new BigDecimal("12.5"), Formatador.lerValor(" R$ 12,5 "));
    }

    @Test
    void lerValorRejeitaTextoInvalidoOuVazio() {
        assertThrows(EntradaInvalidaException.class, () -> Formatador.lerValor("abc"));
        assertThrows(EntradaInvalidaException.class, () -> Formatador.lerValor("  "));
        assertThrows(EntradaInvalidaException.class, () -> Formatador.lerValor(null));
    }

    @Test
    void formatarValorUsaPadraoBrasileiro() {
        assertEquals("R$ 1.234,50", Formatador.formatarValor(new BigDecimal("1234.5")));
        assertEquals("R$ 0,00", Formatador.formatarValor(BigDecimal.ZERO));
    }

    @Test
    void mesIdaEVolta() {
        assertEquals("03/2025", Formatador.formatarMes(YearMonth.of(2025, 3)));
        assertEquals(YearMonth.of(2025, 3), Formatador.lerMes("03/2025"));
    }
}
