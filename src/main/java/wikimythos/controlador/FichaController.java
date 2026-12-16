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
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import wikimythos.App;
import wikimythos.modelo.Epiteto;
import wikimythos.modelo.Evento;
import wikimythos.modelo.EventoDAO;
import wikimythos.modelo.Personaje;
import wikimythos.modelo.PersonajeDAO;

// pnatalla 2, ficha de personaje
public class FichaController {

    @FXML private Label lblNombre;
    @FXML private Label lblDatos;
    @FXML private Label lblDescripcion;
    @FXML private ListView<Epiteto> lstEpitetos;
    @FXML private ListView<String> lstProgenitores;
    @FXML private ListView<String> lstHijos;
    @FXML private ListView<String> lstColaboraciones;
    @FXML private ListView<String> lstLuchas;
    @FXML private TableView<Evento> tablaEventos;
    @FXML private TableColumn<Evento, String> colObra;
    @FXML private TableColumn<Evento, Integer> colCanto;
    @FXML private TableColumn<Evento, String> colEvento;
    @FXML private Button btnArbol;

    private final PersonajeDAO personajeDAO = new PersonajeDAO();
    private final EventoDAO eventoDAO = new EventoDAO();

    private int idPersonaje;
    private String nombre;

    @FXML
    private void initialize() {
        colObra.setCellValueFactory(new PropertyValueFactory<>("obra"));
        colCanto.setCellValueFactory(new PropertyValueFactory<>("canto"));
        colEvento.setCellValueFactory(new PropertyValueFactory<>("titulo"));
    }

    // la pantalla 1 llama a este método después de cargar el FXML
    public void cargar(int idPersonaje) {
        try {
            Personaje p = personajeDAO.buscarPorId(idPersonaje);
            if (p == null) {
                lblNombre.setText("No existe un personaje con ese id");
                return;
            }
            this.idPersonaje = idPersonaje;
            this.nombre = p.getNombreGriego();
            boolean semidios = personajeDAO.esSemidios(idPersonaje);

            lblNombre.setText(p.getNombreGriego());
            lblDatos.setText(
                    "Nombre latino: " + valor(p.getNombreLatino()) + "\n"
                            + "Tipo: " + p.getTipo() + (semidios ? " (semidiós)" : "") + "\n"
                            + "Género: " + valor(p.getGenero()) + "\n"
                            + "Región: " + valor(p.getRegion())
                            + (p.getPueblo() == null ? "" : " (" + p.getPueblo() + ")") + "\n"
                            + "Bando: " + valor(p.getBando()));
            lblDescripcion.setText(valor(p.getDescripcion()));

            lstEpitetos.setItems(FXCollections.observableArrayList(personajeDAO.epitetos(idPersonaje)));
            lstProgenitores.setItems(FXCollections.observableArrayList(
                    conTipo(personajeDAO.progenitores(idPersonaje))));
            lstHijos.setItems(FXCollections.observableArrayList(
                    conTipo(personajeDAO.hijos(idPersonaje))));
            lstColaboraciones.setItems(FXCollections.observableArrayList(
                    personajeDAO.colaboraciones(idPersonaje)));
            lstLuchas.setItems(FXCollections.observableArrayList(personajeDAO.rivales(idPersonaje)));
            tablaEventos.setItems(FXCollections.observableArrayList(eventoDAO.dePersonaje(idPersonaje)));
        } catch (SQLException e) {
            lblNombre.setText("Error de base de datos: " + e.getMessage());
        }
    }

    // pantalla3 abre el árbol genealógico en otra ventana
    @FXML
    private void verArbol() {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("vista/arbol.fxml"));
            Parent raiz = cargador.load();
            ArbolController controlador = cargador.getController();
            controlador.cargar(idPersonaje, nombre);

            Stage ventana = new Stage();
            ventana.setTitle("Árbol genealógico: " + nombre);
            ventana.setScene(new Scene(raiz));
            ventana.setWidth(420);
            ventana.setHeight(520);
            ventana.setMinWidth(350);
            ventana.setMinHeight(400);
            ventana.initOwner(lblNombre.getScene().getWindow());
            ventana.show();
            ventana.centerOnScreen();
        } catch (IOException e) {
            lblNombre.setText("No se puede abrir el árbol: " + e.getMessage());
        }
    }

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) lblNombre.getScene().getWindow();
        ventana.close();
    }

    // "—" en lugar de null
    private String valor(String texto) {
        return texto == null ? "—" : texto;
    }

    // "tetis(dios) el tipo explica por qué Aquiles es semidiós
    private List<String> conTipo(List<Personaje> personajes) {
        return personajes.stream()
                .map(p -> p.getNombreGriego() + " (" + p.getTipo() + ")")
                .toList();
    }
}