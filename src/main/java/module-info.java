module org.example.uno {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires org.slf4j;

    opens org.example.uno to javafx.fxml;
    opens view to javafx.fxml;
    exports org.example.uno;
    exports model;
    exports controller;
    exports db;
    exports view;
}
