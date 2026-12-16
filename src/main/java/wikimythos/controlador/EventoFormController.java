package wikimythos.controlador;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import wikimythos.modelo.EventoDAO;
import wikimythos.modelo.Obra;
import wikimythos.modelo.ObraDAO;
import wikimythos.modelo.Personaje;
import wikimythos.modelo.PersonajeDAO;
import wikimythos.modelo.Region;
import wikimythos.modelo.RegionDAO;

// Pantalla 9: alta de un evento con sus participantes
public class EventoFormController {

    // Los 14 valores del ENUM evento.tipo (01_ddl.sql)
    private static final List<String> TIPOS = List.of(
            "asamblea", "combate", "duelo", "intervencion_divina", "suplica",
            "engano", "viaje", "naufragio", "reconocimiento", "banquete",
            "funeral", "sacrificio", "profecia", "otro");

    private static final Region NINGUNA = new Region(0, "(ninguna)");

    @FXML private TextField txtTitulo;
    @FXML private ComboBox<Obra> cmbObra;
    @FXML private ComboBox<Integer> cmbCanto;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Region> cmbRegion;
    @FXML private TextArea txtDescripcion;
    @FXML private ListView<Personaje> lstPersonajes;
    @FXML private ListView<Personaje> lstParticipantes;
    @FXML private Label lblError;

    private final ObraDAO obraDAO = new ObraDAO();
    private final RegionDAO regionDAO = new RegionDAO();
    private final PersonajeDAO personajeDAO = new PersonajeDAO();
    private final EventoDAO eventoDAO = new EventoDAO();

    private Integer idGuardado;   // null = no se ha guardado nada

    @FXML
    private void initialize() {
        cmbCanto.setItems(FXCollections.observableArrayList(
                IntStream.rangeClosed(1, 24).boxed().toList()));   // R4: canto 1–24
        cmbTipo.setItems(FXCollections.observableArrayList(TIPOS));
        lstPersonajes.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        lstParticipantes.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        try {
            cmbObra.setItems(FXCollections.observableArrayList(obraDAO.listar()));   // Q4.2

            List<Region> regiones = regionDAO.listar();                              // Q1.2
            regiones.add(0, NINGUNA);
            cmbRegion.setItems(FXCollections.observableArrayList(regiones));
            cmbRegion.getSelectionModel().selectFirst();

            // Q9.1 = Q1.1 sin filtros
            lstPersonajes.setItems(FXCollections.observableArrayList(
                    personajeDAO.buscar(null, null, null)));
        } catch (SQLException e) {
            lblError.setText("Error de base de datos: " + e.getMessage());
        }
    }

    // Botón →: pasa los personajes seleccionados a participantes
    @FXML
    private void anadir() {
        mover(lstPersonajes, lstParticipantes);
    }

    // Botón ←: los devuelve a la lista de personajes
    @FXML
    private void quitar() {
        mover(lstParticipantes, lstPersonajes);
    }

    private void mover(ListView<Personaje> origen, ListView<Personaje> destino) {
        List<Personaje> seleccion = new ArrayList<>(origen.getSelectionModel().getSelectedItems());
        origen.getItems().removeAll(seleccion);
        ObservableList<Personaje> lista = destino.getItems();
        lista.addAll(seleccion);
        lista.sort(Comparator.comparing(Personaje::getNombreGriego));
    }

    @FXML
    private void guardar() {
        // 1. Validar en la pantalla, antes de ir a la base de datos
        List<String> errores = new ArrayList<>();
        if (txtTitulo.getText().isBlank()) errores.add("el título");
        if (cmbObra.getValue() == null) errores.add("la obra");
        if (cmbCanto.getValue() == null) errores.add("el canto");
        if (cmbTipo.getValue() == null) errores.add("el tipo");
        if (lstParticipantes.getItems().isEmpty()) errores.add("un participante como mínimo");
        if (!errores.isEmpty()) {
            lblError.setText("Falta: " + String.join(", ", errores) + ".");
            return;
        }

        // 2. Convertir la pantalla en parámetros
        Region region = cmbRegion.getValue();
        Integer idRegion = (region == null || region == NINGUNA) ? null : region.getId();
        String descripcion = txtDescripcion.getText().isBlank() ? null : txtDescripcion.getText().trim();
        List<Integer> ids = lstParticipantes.getItems().stream().map(Personaje::getId).toList();

        // 3. Guardar todo en una transacción (EventoDAO.insertar)
        try {
            idGuardado = eventoDAO.insertar(txtTitulo.getText().trim(), cmbCanto.getValue(),
                    descripcion, cmbTipo.getValue(), cmbObra.getValue().getId(), idRegion, ids);
            cerrar();
        } catch (SQLException e) {
            lblError.setText("No se ha guardado nada: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtTitulo.getScene().getWindow()).close();
    }

    // adminController lo lee cuando se cierra la ventana
    public Integer getIdGuardado() {
        return idGuardado;
    }
}