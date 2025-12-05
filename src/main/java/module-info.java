module miniprojet.miniprojet {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens miniprojet.miniprojet to javafx.fxml;
    exports miniprojet.miniprojet;
}