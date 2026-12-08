package wikimythos.controlador;

import java.sql.SQLException;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import wikimythos.modelo.Obra;
import wikimythos.modelo.ObraDAO;

public class ObrasController {

    @FXML private TableView<Obra> tablaObras;
    @FXML private TableColumn<Obra, Integer> colId;
    @FXML private TableColumn<Obra, String> colTitulo;
    @FXML private Label lblEstado;

    private final ObraDAO obraDAO = new ObraDAO();

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        try {
            tablaObras.setItems(FXCollections.observableArrayList(obraDAO.listar()));
            lblEstado.setText("Conexión correcta: " + tablaObras.getItems().size() + " obras");
        } catch (SQLException e) {
            lblEstado.setText("Error de base de datos: " + e.getMessage());
        }
    }
}