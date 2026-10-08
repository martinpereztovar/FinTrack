package model;

import java.math.BigDecimal;

public record Resumo(BigDecimal receitas, BigDecimal despesas) {

    public BigDecimal saldo() {
        return receitas.subtract(despesas);
    }
}
