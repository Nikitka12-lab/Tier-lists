module Project {
    requires javafx.controls;
    requires javafx.fxml;
    opens org.example to javafx.graphics;
}