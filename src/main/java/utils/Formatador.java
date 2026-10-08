package utils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Formatador {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale PT_BR = new Locale("pt", "BR");

    public static String formatarValor(BigDecimal valor) {
        return String.format(PT_BR, "R$ %,.2f", valor);
    }

    public static String formatarData(LocalDate data) {
        return data.format(FORMATO_DATA);
    }
}
