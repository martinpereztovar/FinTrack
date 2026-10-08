package ui;

import javafx.scene.control.ComboBox;
import utils.Formatador;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Preenche e lê o ComboBox de meses ("Todos os meses" + meses com transações). */
class FiltroMes {
    static final String TODOS = "Todos os meses";

    static void preencher(ComboBox<String> combo, List<YearMonth> meses) {
        String selecionado = combo.getValue();
        List<String> itens = new ArrayList<>();
        itens.add(TODOS);
        meses.forEach(mes -> itens.add(Formatador.formatarMes(mes)));
        combo.getItems().setAll(itens);
        combo.setValue(itens.contains(selecionado) ? selecionado : TODOS);
    }

    static YearMonth selecionado(ComboBox<String> combo) {
        String valor = combo.getValue();
        return valor == null || valor.equals(TODOS) ? null : Formatador.lerMes(valor);
    }
}
