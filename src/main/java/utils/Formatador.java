package utils;

import exceptions.EntradaInvalidaException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Formatador {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_MES = DateTimeFormatter.ofPattern("MM/yyyy");
    private static final Locale PT_BR = new Locale("pt", "BR");

    public static String formatarValor(BigDecimal valor) {
        return String.format(PT_BR, "R$ %,.2f", valor);
    }

    public static String formatarData(LocalDate data) {
        return data.format(FORMATO_DATA);
    }

    public static String formatarMes(YearMonth mes) {
        return mes.format(FORMATO_MES);
    }

    public static YearMonth lerMes(String texto) {
        return YearMonth.parse(texto, FORMATO_MES);
    }

    /** Aceita "1234.56", "1234,56" e "1.234,56" (com ou sem "R$"). */
    public static BigDecimal lerValor(String texto) throws EntradaInvalidaException {
        if (texto == null || texto.isBlank()) {
            throw new EntradaInvalidaException("Informe o valor.");
        }
        String limpo = texto.replace("R$", "").replace(" ", "").trim();
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(limpo);
        } catch (NumberFormatException e) {
            throw new EntradaInvalidaException("Valor inválido: \"" + texto.trim() + "\".");
        }
    }
}
