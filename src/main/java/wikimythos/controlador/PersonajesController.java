package wikimythos.controlador;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import wikimythos.App;
import wikimythos.modelo.Personaje;
import wikimythos.modelo.PersonajeDAO;
import wikimythos.modelo.Region;
import wikimythos.modelo.RegionDAO;

// pantalla 1: búsqueda de personajes
public class PersonajesController {

    private static final String TODOS = "(todos)";
    private static final Region TODAS = new Region(0, "(todas)");

    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Region> cmbRegion;
    @FXML private TableView<Personaje> tablaPersonajes;
    @FXML private TableColumn<Personaje, String> colNombreGriego;
    @FXML private TableColumn<Personaje, String> colNombreLatino;
    @FXML private TableColumn<Personaje, String> colTipo;
    @FXML private TableColumn<Personaje, String> colRegion;
    @FXML private Button btnVerFicha;
    @FXML private Label lblEstado;


    private final PersonajeDAO personajeDAO = new PersonajeDAO();
    private final RegionDAO regionDAO = new RegionDAO();

    @FXML
    private void initialize() {
        colNombreGriego.setCellValueFactory(new PropertyValueFactory<>("nombreGriego"));
        colNombreLatino.setCellValueFactory(new PropertyValueFactory<>("nombreLatino"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colRegion.setCellValueFactory(new PropertyValueFactory<>("region"));

        cmbTipo.setItems(FXCollections.observableArrayList(TODOS, "dios", "mortal", "criatura"));
        cmbTipo.getSelectionModel().selectFirst();

        // ver ficha solo se activa con una fila seleccionada
        btnVerFicha.disableProperty().bind(
                tablaPersonajes.getSelectionModel().selectedItemProperty().isNull());

        // doble clic en una fila = "Ver ficha"
        tablaPersonajes.setOnMouseClicked(evento -> {
            if (evento.getClickCount() == 2) {
                verFicha();
            }
        });

        try {
            List<Region> regiones = regionDAO.listar();
            regiones.add(0, TODAS);
            cmbRegion.setItems(FXCollections.observableArrayList(regiones));
            cmbRegion.getSelectionModel().selectFirst();
            buscar();
        } catch (SQLException e) {
            lblEstado.setText("Error de base de datos: " + e.getMessage());
        }
    }

    // botón buscar y tecla enter en campo nombre
    @FXML
    private void buscar() {
        String nombre = txtNombre.getText().isBlank() ? null : txtNombre.getText().trim();
        String tipo = TODOS.equals(cmbTipo.getValue()) ? null : cmbTipo.getValue();
        Region region = cmbRegion.getValue();
        Integer idRegion = (region == null || region == TODAS) ? null : region.getId();

        try {
            List<Personaje> resultado = personajeDAO.buscar(nombre, tipo, idRegion);
            tablaPersonajes.setItems(FXCollections.observableArrayList(resultado));
            lblEstado.setText(resultado.size() + " personajes");
        } catch (SQLException e) {
            lblEstado.setText("Error de base de datos: " + e.getMessage());
        }
    }

    // pantalla 2: abre la ficha en una ventana secundaria
    // pantalla 2: abre la ficha en una ventana secundaria
    @FXML
    private void verFicha() {
        Personaje seleccionado = tablaPersonajes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("vista/ficha.fxml"));
            Parent raiz = cargador.load();
            FichaController ficha = cargador.getController();
            ficha.cargar(seleccionado.getId());

            Stage ventana = new Stage();
            ventana.setTitle("Ficha: " + seleccionado.getNombreGriego());
            ventana.setScene(new Scene(raiz));
            ventana.setWidth(800);
            ventana.setHeight(560);
            ventana.setMinWidth(700);
            ventana.setMinHeight(500);
            ventana.initOwner(tablaPersonajes.getScene().getWindow());
            ventana.show();
            ventana.centerOnScreen();
        } catch (IOException e) {
            lblEstado.setText("No se puede abrir la ficha: " + e.getMessage());
        }
    }
}
