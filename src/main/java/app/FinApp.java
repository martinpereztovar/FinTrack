package app;

import controller.FinTracker;
import dao.Conexao;
import dao.RecorrenciaDAO;
import dao.TransacaoDAO;
import exceptions.PersistenciaException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import ui.Alertas;
import ui.Navegacao;
import ui.PrincipalController;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public class FinApp extends Application {
    private Connection conexao;

    @Override
    public void start(Stage stage) throws IOException {
        try {
            conexao = Conexao.abrir();
        } catch (PersistenciaException e) {
            Alertas.erro(e.getMessage());
            Platform.exit();
            return;
        }
        FinTracker finTracker = new FinTracker(new TransacaoDAO(conexao), new RecorrenciaDAO(conexao));

        FXMLLoader loader = new FXMLLoader(FinApp.class.getResource("/fxml/principal.fxml"));
        Parent raiz = loader.load();
        PrincipalController controller = loader.getController();
        controller.init(finTracker);

        stage.setTitle("FinTrack");
        stage.setScene(Navegacao.criarCena(raiz));
        stage.setMinWidth(760);
        stage.setMinHeight(480);
        stage.show();
    }

    @Override
    public void stop() throws SQLException {
        if (conexao != null) {
            conexao.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
