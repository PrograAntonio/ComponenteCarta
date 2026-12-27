package es.amonmed.pr32.carta;

import es.amonmed.pr32.carta.models.Tipo;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ApplicationExtension.class)
class CartaTest {

    private Carta carta;

    @Start
    void preparar(Stage stage) {
        carta = new Carta();
        stage.setScene(new Scene(new StackPane(new Group(carta)), 300, 300));
        stage.setAlwaysOnTop(true);
        stage.show();
    }

    private boolean seVe(FxRobot robot, String selector) {
        return robot.from(carta).lookup(selector).<Node>query().isVisible();
    }

    @Test
    @DisplayName("El constructor sin argumentos deja los valores por defecto")
    void estadoInicial(FxRobot robot) {
        assertFalse(carta.isBocaArriba());
        assertFalse(carta.isSeleccionada());
        assertFalse(carta.isDisabled());
        assertEquals(7, carta.getValor());
        assertEquals(Tipo.NUMERICO, carta.getTipo());
        assertEquals(Color.web("#F7C948"), carta.getColor());
        assertNull(carta.getOnVolteada());
        assertNull(carta.getOnSeleccion());

        assertTrue(seVe(robot, "#reverso"));
        assertFalse(seVe(robot, "#frente"));
        assertFalse(seVe(robot, "#borde_carta"));
        assertEquals("7", robot.from(carta).lookup("#valor_carta").<Label>query().getText());
    }

    @Test
    @DisplayName("Los setters actualizan getters y propiedades, y avisan a los listeners")
    void propiedadesObservables(FxRobot robot) {
        List<String> cambios = new ArrayList<>();
        carta.bocaArribaProperty().addListener((o, a, n) -> cambios.add("bocaArriba=" + n));
        carta.seleccionadaProperty().addListener((o, a, n) -> cambios.add("seleccionada=" + n));
        carta.valorProperty().addListener((o, a, n) -> cambios.add("valor=" + n));
        carta.tipoProperty().addListener((o, a, n) -> cambios.add("tipo=" + n));
        carta.colorProperty().addListener((o, a, n) -> cambios.add("color=" + n));

        robot.interact(() -> {
            carta.setBocaArriba(true);
            carta.setSeleccionada(true);
            carta.setValor(3);
            carta.setTipo(Tipo.BLOQUEO);
            carta.setColor(Color.RED);
        });

        assertEquals(List.of("bocaArriba=true", "seleccionada=true", "valor=3",
                "tipo=BLOQUEO", "color=" + Color.RED), cambios);
        assertTrue(carta.isBocaArriba());
        assertTrue(carta.isSeleccionada());
        assertEquals(3, carta.getValor());
        assertEquals(Tipo.BLOQUEO, carta.getTipo());
        assertEquals(Color.RED, carta.getColor());
    }

    @Test
    @DisplayName("El anverso dibuja el número, el símbolo y el color")
    void anverso(FxRobot robot) {
        Label valor = robot.from(carta).lookup("#valor_carta").query();

        robot.interact(() -> carta.setValor(9));
        assertEquals("9", valor.getText());
        assertNull(valor.getGraphic());

        for (Tipo tipo : List.of(Tipo.BLOQUEO, Tipo.INVERTIR, Tipo.ROBA_DOS, Tipo.ROBA_CUATRO)) {
            robot.interact(() -> carta.setTipo(tipo));
            assertEquals("", valor.getText());
            assertNotNull(valor.getGraphic(), "Falta el dibujo de " + tipo);
        }

        robot.interact(() -> carta.setTipo(Tipo.NUMERICO));
        assertEquals("9", valor.getText());
        assertNull(valor.getGraphic());

        robot.interact(() -> carta.setColor(Color.RED));
        StackPane frente = robot.from(carta).lookup("#frente").query();
        assertEquals(Color.RED, frente.getBackground().getFills().getFirst().getFill());
    }

    @Test
    @DisplayName("Un clic selecciona la carta, muestra el borde y lanza SELECCION")
    void clicSelecciona(FxRobot robot) {
        List<CartaEvent> eventos = new ArrayList<>();
        robot.interact(() -> carta.setOnSeleccion(eventos::add));

        robot.clickOn(carta);

        assertTrue(carta.isSeleccionada());
        assertTrue(seVe(robot, "#borde_carta"));
        assertFalse(carta.isBocaArriba());
        assertEquals(1, eventos.size());
        assertEquals(CartaEvent.SELECCION, eventos.getFirst().getEventType());
        assertSame(carta, eventos.getFirst().getSource());
    }

    @Test
    @DisplayName("Un doble clic voltea la carta y lanza VOLTEADA")
    void dobleClicVoltea(FxRobot robot) {
        List<CartaEvent> eventos = new ArrayList<>();
        robot.interact(() -> carta.setOnVolteada(eventos::add));

        robot.doubleClickOn(carta);

        assertTrue(carta.isBocaArriba());
        assertTrue(seVe(robot, "#frente"));
        assertFalse(seVe(robot, "#reverso"));
        assertEquals(1, eventos.size());
        assertEquals(CartaEvent.VOLTEADA, eventos.getFirst().getEventType());

        robot.interact(carta::voltear);
        assertFalse(seVe(robot, "#frente"));
        assertTrue(seVe(robot, "#reverso"));
        assertEquals(2, eventos.size());
    }

    @Test
    @DisplayName("El botón derecho no hace nada")
    void clicDerecho(FxRobot robot) {
        robot.clickOn(carta, MouseButton.SECONDARY);
        assertFalse(carta.isSeleccionada());
        assertFalse(carta.isBocaArriba());
    }

    @Test
    @DisplayName("Una carta desactivada se atenúa e ignora el ratón")
    void desactivada(FxRobot robot) {
        List<CartaEvent> eventos = new ArrayList<>();
        robot.interact(() -> {
            carta.addEventHandler(CartaEvent.ANY, eventos::add);
            carta.setDisable(true);
        });

        robot.doubleClickOn(carta);

        assertEquals(0.4, carta.getOpacity(), 0.001);
        assertFalse(carta.isSeleccionada());
        assertFalse(carta.isBocaArriba());
        assertTrue(eventos.isEmpty());

        //Al activarla vuelve a responder, así que el clic sí llegaba a su sitio.
        robot.interact(() -> carta.setDisable(false));
        robot.sleep(700).clickOn(carta);
        assertTrue(carta.isSeleccionada());
        assertEquals(1, eventos.size());
    }

    @Test
    @DisplayName("Quitar el manejador deja de recibir eventos")
    void quitarManejador(FxRobot robot) {
        List<CartaEvent> eventos = new ArrayList<>();
        robot.interact(() -> {
            carta.setOnVolteada(eventos::add);
            carta.setOnVolteada(null);
            carta.voltear();
        });
        assertTrue(eventos.isEmpty());
    }

    @Test
    @DisplayName("La carta se puede cargar varias veces, como hace Scene Builder")
    void variosCargadoresDeClases(FxRobot robot) throws Exception {
        URL[] rutas = {
                Carta.class.getProtectionDomain().getCodeSource().getLocation(),
                raizDeRecursos()
        };
        //Oculto las clases de la carta para que cada cargador tenga que cargar las suyas.
        ClassLoader sinCarta = new ClassLoader(Carta.class.getClassLoader()) {
            @Override
            protected Class<?> loadClass(String nombre, boolean resolver) throws ClassNotFoundException {
                if (nombre.startsWith("es.amonmed.")) {
                    throw new ClassNotFoundException(nombre);
                }
                return super.loadClass(nombre, resolver);
            }
        };

        for (int i = 0; i < 2; i++) {
            try (URLClassLoader cargador = new URLClassLoader(rutas, sinCarta)) {
                Class<?> clase = cargador.loadClass("es.amonmed.pr32.carta.Carta");
                assertNotSame(Carta.class, clase);
                robot.interact(() -> assertDoesNotThrow(() -> clase.getConstructor().newInstance()));
            }
        }
    }

    private URL raizDeRecursos() throws Exception {
        String ruta = "views/Carta.fxml";
        String fxml = Carta.class.getResource(ruta).toString();
        return URI.create(fxml.replace("es/amonmed/pr32/carta/" + ruta, "")).toURL();
    }
}
