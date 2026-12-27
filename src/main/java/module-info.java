module es.amonmed.pr32.carta {
    requires javafx.controls;
    requires javafx.fxml;


    opens es.amonmed.pr32.carta to javafx.fxml;
    exports es.amonmed.pr32.carta;
    exports es.amonmed.pr32.carta.models;
    exports es.amonmed.pr32.carta.Controllers;
    opens es.amonmed.pr32.carta.Controllers to javafx.fxml;
}