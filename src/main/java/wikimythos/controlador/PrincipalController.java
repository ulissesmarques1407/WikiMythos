package wikimythos.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

// la ventana principal muestra u oculta la pestaña de adm
public class PrincipalController {

    @FXML private TabPane pestanas;
    @FXML private Tab tabAdmin;
    @FXML private CheckBox chkAdmin;

    @FXML
    private void initialize() {
        pestanas.getTabs().remove(tabAdmin);   // oculta al empezar!
    }

    @FXML
    private void cambiarModo() {
        if (chkAdmin.isSelected()) {
            pestanas.getTabs().add(tabAdmin);
            pestanas.getSelectionModel().select(tabAdmin);
        } else {
            pestanas.getTabs().remove(tabAdmin);
        }
    }
}