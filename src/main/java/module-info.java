module ru.hazov.voronacropper {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    opens ru.hazov.voronacropper to javafx.fxml;
    exports ru.hazov.voronacropper;
    opens ru.hazov.voronacropper.components to javafx.fxml;
    exports ru.hazov.voronacropper.components;
}