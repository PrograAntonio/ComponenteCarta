package es.amonmed.carta.Controllers;

import es.amonmed.carta.models.Tipo;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class CartaControlador {

    //Estas son las dos caras y el borde que tengo en Carta.fxml.
    @FXML
    private StackPane frente;
    @FXML
    private StackPane reverso;
    @FXML
    private StackPane borde_carta;
    //Para probar el componente, el doble clic voltea una carta seleccionada.
    @FXML
    private void voltearCarta(MouseEvent evento) {
        if (evento.getClickCount() == 2 && borde_carta.isVisible()) {
            setBocaArriba(!frente.isVisible());
        }
    }

    @FXML
    private Label valor_carta;

    //Uso esto para decidir qué cara se ve al preparar la mesa.
    public void setBocaArriba(boolean bocaArriba) {
        frente.setVisible(bocaArriba);
        reverso.setVisible(!bocaArriba);
    }

    //Pongo el número en el texto del frente.
    public void setValor(int valor) {
        valor_carta.setGraphic(null);
        valor_carta.setText(String.valueOf(valor));
    }

    //Cambio el texto por un dibujo cuando la carta tiene un efecto.
    public void setSimbolo(Tipo tipo) {
        valor_carta.setText("");
        Node dibujo = switch (tipo) {
            case BLOQUEO -> new Label("⊘");
            case INVERTIR -> new Label("⇄");
            case ROBA_DOS -> dibujarCartas(2);
            case ROBA_CUATRO -> dibujarRobaCuatro();
            case NUMERICO -> null;
        };
        //Con este if, comprobamos si dibujo coincide con un texto este le pone el formato de abajo.
        if (dibujo instanceof Label simbolo) {
            simbolo.setStyle("-fx-font-family: 'Segoe UI Symbol'; -fx-font-size: 52px;");
        }
        valor_carta.setGraphic(dibujo);
    }

    private VBox dibujarRobaCuatro() {
        //Pongo el +4 debajo de las cuatro cartas de colores.
        Label cantidad = new Label("+4");
        cantidad.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        VBox dibujo = new VBox(4, dibujarCartas(4), cantidad);
        dibujo.setAlignment(Pos.CENTER);
        return dibujo;
    }

    //Este layout lo creo para dibujar en horizontal los iconos de las cartas dentro de la propia carta
    private HBox dibujarCartas(int cantidad) {
        //Apilo dos o cuatro cartas pequeñas para indicar cuántas hay que robar.
        HBox dibujo = new HBox(-8);
        dibujo.setAlignment(Pos.CENTER);
        Color[] colores = {Color.web("#F87171"), Color.web("#F8C948"),
                Color.web("#22C55E"), Color.web("#60A5FA")};
        for (int i = 0; i < cantidad; i++) {
            Color relleno = cantidad == 4 ? colores[i] : Color.WHITE;
            Rectangle miniCarta = new Rectangle(22, 32, relleno);
            miniCarta.setArcWidth(8);
            miniCarta.setArcHeight(8);
            miniCarta.setStroke(Color.web("#243041"));
            miniCarta.setStrokeWidth(2);
            dibujo.getChildren().add(miniCarta);
        }
        return dibujo;
    }

    //Cambio el fondo del frente y conservo las esquinas redondeadas.
    public void setColor(String color) {
        frente.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 12;");
    }

    //Muestro u oculto el marco de selección.
    public void setSeleccionda(boolean seleccionada) {
        borde_carta.setVisible(seleccionada);
    }

}
