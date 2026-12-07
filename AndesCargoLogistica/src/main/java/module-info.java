module com.example.andescargologistica {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.andescargologistica to javafx.fxml;
    exports com.example.andescargologistica;
}