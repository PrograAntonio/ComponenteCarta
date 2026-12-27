package es.amonmed.pr32.carta;

import es.amonmed.pr32.carta.Controllers.CartaControlador;
import es.amonmed.pr32.carta.models.Tipo;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.fxml.FXMLLoader;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Carta de juego con dos caras.
 * Un clic la selecciona o la deselecciona y un doble clic le da la vuelta.
 */
public class Carta extends AnchorPane {

    /** Color del anverso si no se indica otro. */
    public static final Color COLOR_INICIAL = Color.web("#F7C948");
    /** Número del anverso si no se indica otro. */
    public static final int VALOR_INICIAL = 7;

    private final CartaControlador controlador;

    private final BooleanProperty bocaArriba = new SimpleBooleanProperty(this, "bocaArriba", false);
    private final BooleanProperty seleccionada = new SimpleBooleanProperty(this, "seleccionada", false);
    private final IntegerProperty valor = new SimpleIntegerProperty(this, "valor", VALOR_INICIAL);
    private final ObjectProperty<Tipo> tipo = new SimpleObjectProperty<>(this, "tipo", Tipo.NUMERICO);
    private final ObjectProperty<Color> color = new SimpleObjectProperty<>(this, "color", COLOR_INICIAL);

    private final ObjectProperty<EventHandler<CartaEvent>> onVolteada =
            crearManejador("onVolteada", CartaEvent.VOLTEADA);
    private final ObjectProperty<EventHandler<CartaEvent>> onSeleccion =
            crearManejador("onSeleccion", CartaEvent.SELECCION);

    public Carta() {
        controlador = cargarVista();
        getStyleClass().add("carta");

        //Cada vez que cambia una propiedad, actualizo la vista y aviso con un evento si hace falta.
        bocaArriba.addListener((obs, antes, ahora) -> {
            controlador.setBocaArriba(ahora);
            fireEvent(new CartaEvent(this, this, CartaEvent.VOLTEADA));
        });
        seleccionada.addListener((obs, antes, ahora) -> {
            controlador.setSeleccionada(ahora);
            fireEvent(new CartaEvent(this, this, CartaEvent.SELECCION));
        });
        valor.addListener((obs, antes, ahora) -> pintarAnverso());
        tipo.addListener((obs, antes, ahora) -> pintarAnverso());
        color.addListener((obs, antes, ahora) -> pintarColor());

        pintarAnverso();
        pintarColor();
        addEventHandler(MouseEvent.MOUSE_CLICKED, this::alHacerClic);
    }

    public Carta(int valor, Color color) {
        this();
        setValor(valor);
        setColor(color);
    }

    public Carta(Tipo tipo, Color color) {
        this();
        setTipo(tipo);
        setColor(color);
    }

    private CartaControlador cargarVista() {
        FXMLLoader cargador = new FXMLLoader(Carta.class.getResource("views/Carta.fxml"));
        cargador.setRoot(this);
        //Scene Builder carga el jar con su propio cargador de clases, así que indico el de la carta.
        cargador.setClassLoader(Carta.class.getClassLoader());
        try {
            cargador.load();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar Carta.fxml", e);
        }
        return cargador.getController();
    }

    private void alHacerClic(MouseEvent evento) {
        if (evento.getButton() != MouseButton.PRIMARY) {
            return;
        }
        if (evento.getClickCount() == 1) {
            setSeleccionada(!isSeleccionada());
        } else if (evento.getClickCount() == 2) {
            voltear();
        }
    }

    private void pintarAnverso() {
        if (getTipo() == null || getTipo() == Tipo.NUMERICO) {
            controlador.setValor(getValor());
        } else {
            controlador.setSimbolo(getTipo());
        }
    }

    private void pintarColor() {
        Color c = getColor() == null ? COLOR_INICIAL : getColor();
        controlador.setColor(String.format("#%02X%02X%02X%02X",
                Math.round(c.getRed() * 255), Math.round(c.getGreen() * 255),
                Math.round(c.getBlue() * 255), Math.round(c.getOpacity() * 255)));
    }

    private ObjectProperty<EventHandler<CartaEvent>> crearManejador(String nombre, EventType<CartaEvent> evento) {
        return new SimpleObjectProperty<>(this, nombre) {
            @Override
            protected void invalidated() {
                setEventHandler(evento, get());
            }
        };
    }

    /** Muestra la cara contraria a la que se ve ahora. */
    public void voltear() {
        setBocaArriba(!isBocaArriba());
    }

    public boolean isBocaArriba() { return bocaArriba.get(); }
    public void setBocaArriba(boolean bocaArriba) { this.bocaArriba.set(bocaArriba); }
    public BooleanProperty bocaArribaProperty() { return bocaArriba; }

    public boolean isSeleccionada() { return seleccionada.get(); }
    public void setSeleccionada(boolean seleccionada) { this.seleccionada.set(seleccionada); }
    public BooleanProperty seleccionadaProperty() { return seleccionada; }

    public int getValor() { return valor.get(); }
    public void setValor(int valor) { this.valor.set(valor); }
    public IntegerProperty valorProperty() { return valor; }

    public Tipo getTipo() { return tipo.get(); }
    public void setTipo(Tipo tipo) { this.tipo.set(tipo); }
    public ObjectProperty<Tipo> tipoProperty() { return tipo; }

    public Color getColor() { return color.get(); }
    public void setColor(Color color) { this.color.set(color); }
    public ObjectProperty<Color> colorProperty() { return color; }

    public EventHandler<CartaEvent> getOnVolteada() { return onVolteada.get(); }
    public void setOnVolteada(EventHandler<CartaEvent> manejador) { onVolteada.set(manejador); }
    public ObjectProperty<EventHandler<CartaEvent>> onVolteadaProperty() { return onVolteada; }

    public EventHandler<CartaEvent> getOnSeleccion() { return onSeleccion.get(); }
    public void setOnSeleccion(EventHandler<CartaEvent> manejador) { onSeleccion.set(manejador); }
    public ObjectProperty<EventHandler<CartaEvent>> onSeleccionProperty() { return onSeleccion; }
}
