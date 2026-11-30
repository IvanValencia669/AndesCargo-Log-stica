module com.example.andrescargologistica {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.andrescargologistica to javafx.fxml;
    exports com.example.andrescargologistica;
}