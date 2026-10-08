package ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;

public class Navegacao {
    public static final String ESTILO = "/css/estilo.css";

    public static Scene criarCena(Parent raiz) {
        Scene cena = new Scene(raiz);
        cena.getStylesheets().add(Navegacao.class.getResource(ESTILO).toExternalForm());
        return cena;
    }

    /** Abre a tela FXML numa janela modal, deixa o chamador configurar o controller e espera o fechamento. */
    public static <C> void abrirModal(String recurso, String titulo, Window dono, Consumer<C> preparar) {
        try {
            FXMLLoader loader = new FXMLLoader(Navegacao.class.getResource(recurso));
            Parent raiz = loader.load();
            C controller = loader.getController();
            preparar.accept(controller);

            Stage janela = new Stage();
            janela.initOwner(dono);
            janela.initModality(Modality.WINDOW_MODAL);
            janela.setTitle(titulo);
            janela.setScene(criarCena(raiz));
            janela.setResizable(false);
            janela.showAndWait();
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível carregar a tela " + recurso, e);
        }
    }
}
