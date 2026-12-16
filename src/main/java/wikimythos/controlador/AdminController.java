package wikimythos.controlador;

import java.io.IOException;
import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import wikimythos.App;
import wikimythos.modelo.Personaje;
import wikimythos.modelo.PersonajeDAO;

// pantalla 7: administración
public class AdminController {

    @FXML private TableView<Personaje> tablaPersonajes;
    @FXML private TableColumn<Personaje, String> colNombre;
    @FXML private TableColumn<Personaje, String> colTipo;
    @FXML private TableColumn<Personaje, String> colRegion;
    @FXML private Label lblEstado;

    private final PersonajeDAO personajeDAO = new PersonajeDAO();

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreGriego"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colRegion.setCellValueFactory(new PropertyValueFactory<>("region"));
        try {
            // Q7.1 = Q1.1 con los tres filtros a null
            tablaPersonajes.setItems(FXCollections.observableArrayList(
                    personajeDAO.buscar(null, null, null)));
        } catch (SQLException e) {
            lblEstado.setText("Error de base de datos: " + e.getMessage());
        }
    }

    // pantalla 9 formulario de evento, en una ventana modal
    @FXML
    private void nuevoEvento() {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("vista/evento.fxml"));
            Parent raiz = cargador.load();
            EventoFormController formulario = cargador.getController();

            Stage ventana = new Stage();
            ventana.setTitle("Nuevo evento");
            ventana.setScene(new Scene(raiz));
            ventana.setWidth(820);
            ventana.setHeight(520);
            ventana.initOwner(tablaPersonajes.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.showAndWait();   // espera hasta que se cierra el formulario

            Integer id = formulario.getIdGuardado();
            lblEstado.setText(id == null ? "Alta cancelada" : "Evento guardado con el id " + id);
        } catch (IOException e) {
            lblEstado.setText("No se puede abrir el formulario: " + e.getMessage());
        }
    }
}