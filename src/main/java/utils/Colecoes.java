package utils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class Colecoes {

    public static <T> List<T> filtrar(Collection<? extends T> itens, Predicate<? super T> criterio) {
        List<T> resultado = new ArrayList<>();
        for (T item : itens) {
            if (criterio.test(item)) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    /** Aceita coleção de qualquer tipo (curinga ?), pois só precisa da quantidade. */
    public static String descreverQuantidade(Collection<?> itens) {
        int quantidade = itens.size();
        return quantidade + (quantidade == 1 ? " registro" : " registros");
    }

    public static <T> BigDecimal somar(Collection<? extends T> itens, Function<? super T, BigDecimal> extrator) {
        BigDecimal total = BigDecimal.ZERO;
        for (T item : itens) {
            total = total.add(extrator.apply(item));
        }
        return total;
    }
}
