package utils;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ColecoesTest {

    @Test
    void descreverQuantidadeAceitaColecaoDeQualquerTipo() {
        assertEquals("0 registros", Colecoes.descreverQuantidade(List.of()));
        assertEquals("1 registro", Colecoes.descreverQuantidade(List.of("a")));
        assertEquals("2 registros", Colecoes.descreverQuantidade(Set.of(1, 2)));
    }

    @Test
    void filtrarAceitaCriterioDeSuperTipo() {
        List<Integer> numeros = List.of(1, 2, 3, 4);

        List<Integer> pares = Colecoes.filtrar(numeros, (Number n) -> n.intValue() % 2 == 0);

        assertEquals(List.of(2, 4), pares);
    }

    @Test
    void somarUsaExtratorDeSuperTipo() {
        List<String> textos = List.of("1.50", "2.25");

        BigDecimal total = Colecoes.somar(textos, (Object o) -> new BigDecimal(o.toString()));

        assertEquals(new BigDecimal("3.75"), total);
    }
}
