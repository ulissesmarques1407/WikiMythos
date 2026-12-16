package wikimythos.controlador;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.stage.Stage;
import wikimythos.modelo.ArbolDAO;
import wikimythos.modelo.Vinculo;

// pantalla 3, de  árbol genealógico
public class ArbolController {

    private static final int NIVEL_MAXIMO = 10;   // el mismo freno que en SQL

    @FXML private RadioButton rbDescendientes;
    @FXML private TreeView<String> arbol;
    @FXML private Label lblEstado;

    private final ArbolDAO arbolDAO = new ArbolDAO();

    private int idPersonaje;
    private String nombre;

    // la ficha llama a este método después de cargar el FXML
    public void cargar(int idPersonaje, String nombre) {
        this.idPersonaje = idPersonaje;
        this.nombre = nombre;
        mostrar();
    }

    // se ejecuta al abrir la ventana y al cambiar de opción
    @FXML
    private void mostrar() {
        boolean descendientes = rbDescendientes.isSelected();
        try {
            List<Vinculo> vinculos = descendientes
                    ? arbolDAO.descendientes(idPersonaje)
                    : arbolDAO.antepasados(idPersonaje);

            // agrupa las aristas por el personaje del que salen
            Map<Integer, List<Vinculo>> ramas = new HashMap<>();
            for (Vinculo v : vinculos) {
                int origen = descendientes ? v.getIdProgenitor() : v.getIdHijo();
                ramas.computeIfAbsent(origen, k -> new ArrayList<>()).add(v);
            }

            TreeItem<String> raiz = new TreeItem<>(nombre);
            construir(raiz, idPersonaje, ramas, descendientes, 1);
            raiz.setExpanded(true);
            arbol.setRoot(raiz);

            lblEstado.setText(vinculos.isEmpty()
                    ? (descendientes ? "Sin descendientes registrados" : "Sin antepasados registrados")
                    : vinculos.size() + " vínculos");
        } catch (SQLException e) {
            lblEstado.setText("Error de base de datos: " + e.getMessage());
        }
    }

    // se ñaden las ramas de un personaje y, después, las ramas de cada rama en recursión
    private void construir(TreeItem<String> item, int id, Map<Integer, List<Vinculo>> ramas,
                           boolean descendientes, int nivel) {
        if (nivel > NIVEL_MAXIMO) {
            return;
        }
        for (Vinculo v : ramas.getOrDefault(id, List.of())) {
            int idSiguiente = descendientes ? v.getIdHijo() : v.getIdProgenitor();
            String nombreSiguiente = descendientes ? v.getHijo() : v.getProgenitor();

            TreeItem<String> hijo = new TreeItem<>(nombreSiguiente);
            hijo.setExpanded(true);
            item.getChildren().add(hijo);
            construir(hijo, idSiguiente, ramas, descendientes, nivel + 1);
        }
    }

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) arbol.getScene().getWindow();
        ventana.close();
    }
}