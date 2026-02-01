module group06.elevatorescape {

    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;
    requires transitive javafx.base;

    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.annotation;

    opens group06.elevatorescape.location to com.fasterxml.jackson.databind;
    opens group06.elevatorescape.object to com.fasterxml.jackson.databind;
    opens group06.elevatorescape.character to com.fasterxml.jackson.databind;

    opens group06.elevatorescape to javafx.fxml;
    opens group06.elevatorescape.player to javafx.fxml;

    exports group06.elevatorescape;
    exports group06.elevatorescape.player;
    exports group06.elevatorescape.location;
    exports group06.elevatorescape.character;
    exports group06.elevatorescape.object;
}
