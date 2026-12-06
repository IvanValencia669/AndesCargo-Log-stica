module com.example.andrescargologistica {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.andrescargologistica to javafx.fxml;
    exports com.example.andrescargologistica;
}