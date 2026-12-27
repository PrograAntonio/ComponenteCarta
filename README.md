# Carta: componente JavaFX

`Carta` es un componente visual de JavaFX que representa una carta de juego con dos caras. Se puede usar desde Java, desde FXML o arrastrándolo en Scene Builder.

- Un **clic** la selecciona o la deselecciona.
- Un **doble clic** le da la vuelta.
- Muestra un número o el símbolo de una carta especial, con el color que elijas.
- Avisa con **eventos propios** cuando se voltea o cambia su selección.

| Reverso | Anverso | Seleccionada | Desactivada |
|:---:|:---:|:---:|:---:|
| <img src="docs/images/reverso.png" width="140" alt="Carta boca abajo"> | <img src="docs/images/anverso.png" width="140" alt="Carta boca arriba con un 7"> | <img src="docs/images/seleccionada.png" width="140" alt="Carta con borde azul de selección"> | <img src="docs/images/desactivada.png" width="140" alt="Carta desactivada y atenuada"> |

Cartas especiales: `BLOQUEO`, `INVERTIR`, `ROBA_DOS` y `ROBA_CUATRO`.

<img src="docs/images/tipos.png" width="540" alt="Los cuatro tipos de carta especial">

## Requisitos

- Java 25 o superior.
- JavaFX 25 (`javafx.controls` y `javafx.fxml`). El `.jar` incluye los recursos de la carta, pero no JavaFX.

## Instalación

### En un proyecto Gradle

1. Descarga `carta-component-1.0.0.jar` desde [Releases](https://github.com/PrograAntonio/ComponenteCarta/releases).
2. Crea una carpeta `libs` en la raíz de tu proyecto y copia dentro el archivo.
3. Añade la dependencia en `build.gradle.kts`:

   ```kotlin
   dependencies {
       implementation(files("libs/carta-component-1.0.0.jar"))
   }
   ```

   O, si usas `build.gradle` (Groovy):

   ```groovy
   dependencies {
       implementation files('libs/carta-component-1.0.0.jar')
   }
   ```

4. Si tu proyecto tiene `module-info.java`, añade:

   ```java
   requires es.amonmed.pr32.carta;
   ```

### En Gluon Scene Builder

Necesitas una versión de Scene Builder que funcione con Java 25 o superior. Está comprobado con Scene Builder 26.

1. Abre Scene Builder y crea o abre un archivo FXML.
2. En el panel **Library**, pulsa el icono del engranaje y elige **JAR/FXML Manager**.
3. Pulsa **Add Library/FXML from file system** y selecciona `carta-component-1.0.0.jar`.
4. En la ventana de importación, deja marcada la clase `Carta` y pulsa **Import Component**.
5. Cierra el gestor. `Carta` aparece en la sección **Custom** del panel Library.
6. Arrástrala al lienzo. Sus propiedades se editan en el panel **Inspector**, apartado **Properties**, grupo **Custom**.

## Manual de uso

### Propiedades

Cada propiedad tiene *getter*, *setter* y método `...Property()` para enlazarla o escuchar sus cambios.

| Propiedad | Tipo | Valor por defecto | Descripción |
|---|---|---|---|
| `bocaArriba` | `boolean` | `false` | `true` muestra el anverso y `false` el reverso. |
| `seleccionada` | `boolean` | `false` | Muestra u oculta el borde azul. |
| `valor` | `int` | `7` | Número del anverso. Solo se ve si `tipo` es `NUMERICO`. |
| `tipo` | `Tipo` | `NUMERICO` | `NUMERICO`, `ROBA_DOS`, `BLOQUEO`, `INVERTIR` o `ROBA_CUATRO`. |
| `color` | `Color` | `#F7C948` | Color de fondo del anverso. |
| `disable` | `boolean` | `false` | Heredada de JavaFX. Atenúa la carta e ignora el ratón. |

### Constructores y métodos

| Elemento | Descripción |
|---|---|
| `Carta()` | Carta con los valores por defecto. |
| `Carta(int valor, Color color)` | Carta numérica. |
| `Carta(Tipo tipo, Color color)` | Carta especial. |
| `voltear()` | Muestra la cara contraria. |

### Eventos

| Evento | Atajo | Cuándo se lanza |
|---|---|---|
| `CartaEvent.VOLTEADA` | `setOnVolteada` / `onVolteada` | Al cambiar `bocaArriba`, con el ratón o por código. |
| `CartaEvent.SELECCION` | `setOnSeleccion` / `onSeleccion` | Al cambiar `seleccionada`, con el ratón o por código. |
| `CartaEvent.ANY` | `addEventHandler` | Con cualquiera de los dos anteriores. |

> Un doble clic empieza con un primer clic, así que también cambia la selección: lanza `SELECCION` y después `VOLTEADA`.

### Ejemplo en Java

```java
import es.amonmed.pr32.carta.Carta;
import es.amonmed.pr32.carta.models.Tipo;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Ejemplo extends Application {
    @Override
    public void start(Stage stage) {
        Carta cinco = new Carta(5, Color.web("#60A5FA"));
        cinco.setBocaArriba(true);
        cinco.setOnSeleccion(e -> System.out.println("Seleccionada: " + cinco.isSeleccionada()));

        Carta bloqueo = new Carta(Tipo.BLOQUEO, Color.web("#F87171"));
        bloqueo.setOnVolteada(e -> System.out.println("Boca arriba: " + bloqueo.isBocaArriba()));

        stage.setScene(new Scene(new HBox(12, cinco, bloqueo)));
        stage.show();
    }
}
```

### Ejemplo en FXML

```xml
<?xml version="1.0" encoding="UTF-8"?>

<?import es.amonmed.pr32.carta.Carta?>
<?import javafx.scene.layout.HBox?>

<HBox spacing="12" xmlns="http://javafx.com/javafx/25" xmlns:fx="http://javafx.com/fxml/1">
    <Carta fx:id="numero" bocaArriba="true" valor="5" color="#60A5FA"/>
    <Carta bocaArriba="true" tipo="ROBA_DOS" color="#22C55E" seleccionada="true"/>
    <Carta disable="true"/>
</HBox>
```

Con un controlador puedes añadir `onVolteada="#alVoltear"` y recibir el evento así:

```java
@FXML
private void alVoltear(CartaEvent evento) {
    Carta carta = (Carta) evento.getSource();
}
```

## Guía de contribución

1. Haz un *fork* y crea una rama para tu cambio.
2. Instala JDK 25 y el SDK de JavaFX 25. El proyecto lo busca en `C:\Java\JavaFx-SDK-25`; si lo tienes en otra carpeta, cambia `javafxSdk` en `build.gradle.kts`.
3. Haz el cambio respetando la estructura:

   | Ruta | Contenido |
   |---|---|
   | `src/main/java/.../Carta.java` | Propiedades, eventos e interacción. |
   | `src/main/java/.../CartaEvent.java` | Tipos de evento. |
   | `src/main/java/.../Controllers/` | Dibujo de las caras. |
   | `src/main/java/.../models/` | Tipos de carta. |
   | `src/main/resources/.../` | Carpetas `views` (FXML), `styles` (CSS) y `pictures` (imágenes). |
   | `src/test/java/.../CartaTest.java` | Pruebas. |

4. Añade una prueba en `CartaTest.java` y ejecuta `./gradlew test`. Las pruebas mueven el ratón de verdad: no lo toques mientras se ejecutan.
5. Abre un *pull request* explicando el cambio, con una captura si afecta al aspecto.

Algunas ideas:

- **Nuevo tipo de carta:** añádelo a `Tipo` y dibuja su símbolo en `CartaControlador.setSimbolo`.
- **Nuevo estilo de baraja:** guarda la imagen en `pictures` y crea una propiedad en `Carta` para elegir el reverso.
- **Animación al voltear:** cambia `CartaControlador.setBocaArriba`, que es el único punto donde se alternan las caras.

Las herramientas y librerías del proyecto se describen en [TOOLS.md](TOOLS.md).
