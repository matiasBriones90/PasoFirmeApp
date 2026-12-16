module cl.duoc.pasofirme {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens cl.duoc.pasofirme.controller to javafx.fxml;
    exports cl.duoc.pasofirme;
}
