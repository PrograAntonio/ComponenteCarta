module es.amonmed.carta {
    requires javafx.controls;
    requires javafx.fxml;


    opens es.amonmed.carta to javafx.fxml;
    exports es.amonmed.carta;
    exports es.amonmed.carta.Controllers;
    opens es.amonmed.carta.Controllers to javafx.fxml;
}