package ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

public class Alertas {

    public static void erro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensagem, ButtonType.OK);
        alerta.setTitle("FinTrack");
        alerta.setHeaderText("Algo deu errado");
        alerta.showAndWait();
    }

    public static boolean confirmar(Window dono, String titulo, String mensagem) {
        ButtonType sim = new ButtonType("Sim", javafx.scene.control.ButtonBar.ButtonData.YES);
        ButtonType nao = new ButtonType("Não", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensagem, sim, nao);
        alerta.initOwner(dono);
        alerta.setTitle("FinTrack");
        alerta.setHeaderText(titulo);
        return alerta.showAndWait().filter(botao -> botao == sim).isPresent();
    }
}
