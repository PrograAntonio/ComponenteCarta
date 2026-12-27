package es.amonmed.pr32.carta;

import javafx.event.Event;
import javafx.event.EventTarget;
import javafx.event.EventType;

import java.util.UUID;

/** Eventos propios que lanza una {@link Carta}. */
public class CartaEvent extends Event {

    /**
     * Tipo padre: sirve para escuchar todos los eventos de la carta.
     * El nombre lleva un identificador porque JavaFX no admite nombres repetidos
     * y Scene Builder carga esta clase varias veces.
     */
    public static final EventType<CartaEvent> ANY =
            new EventType<>(Event.ANY, "CARTA_" + UUID.randomUUID());
    /** La carta ha cambiado de cara. */
    public static final EventType<CartaEvent> VOLTEADA = new EventType<>(ANY, "CARTA_VOLTEADA");
    /** La carta se ha seleccionado o ha dejado de estarlo. */
    public static final EventType<CartaEvent> SELECCION = new EventType<>(ANY, "CARTA_SELECCION");

    public CartaEvent(Object origen, EventTarget destino, EventType<? extends CartaEvent> tipo) {
        super(origen, destino, tipo);
    }
}
