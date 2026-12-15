package wikimythos;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage ventana) throws IOException {
        FXMLLoader cargador = new FXMLLoader(App.class.getResource("vista/principal.fxml"));
        ventana.setScene(new Scene(cargador.load()));
        ventana.setTitle("WikiMythos");
        ventana.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}