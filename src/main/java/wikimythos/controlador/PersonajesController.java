package wikimythos.controlador;

import java.sql.SQLException;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import wikimythos.modelo.Personaje;
import wikimythos.modelo.PersonajeDAO;
import wikimythos.modelo.Region;
import wikimythos.modelo.RegionDAO;

// Pantalla 1: búsqueda de personajes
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

        // "Ver ficha solo se activa con una fila seleccionada
        btnVerFicha.disableProperty().bind(
                tablaPersonajes.getSelectionModel().selectedItemProperty().isNull());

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

    // Botón buscar y tecla enter en campo nombre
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

    // Pantalla 2
    @FXML
    private void verFicha() {
        lblEstado.setText("La ficha de personaje llega en la pantalla 2.");
    }
}