module cl.cajaAutoLavado {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.cajaAutoLavado.controller to javafx.fxml;
    exports cl.cajaAutoLavado;
}
