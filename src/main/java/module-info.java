module wikimythos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens wikimythos.controlador to javafx.fxml;
    opens wikimythos.modelo to javafx.base;

    exports wikimythos;
}