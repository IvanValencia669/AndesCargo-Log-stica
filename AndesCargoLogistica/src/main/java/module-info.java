module com.example.andescargologistica {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.andescargologistica to javafx.fxml;
    opens com.example.andescargologistica.controller to javafx.fxml;
    opens com.example.andescargologistica.model to javafx.base;

    exports com.example.andescargologistica;
}