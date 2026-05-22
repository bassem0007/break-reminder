module org.example.breakreminder {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    opens org.example.breakreminder to javafx.fxml;
    exports org.example.breakreminder;
}