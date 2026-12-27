# Catálogo de herramientas y librerías

Tecnologías utilizadas para diseñar, programar, probar y distribuir el componente `Carta`.

## 1. Diseño y maquetación visual

| Herramienta | Función en el proyecto |
|---|---|
| **Gluon Scene Builder 26** | Editor visual de FXML. Sirve para maquetar la vista y para comprobar que el `.jar` se puede importar, arrastrar al lienzo y configurar desde el Inspector. |
| **FXML** | Lenguaje XML que describe la interfaz. [`Carta.fxml`](src/main/resources/es/amonmed/pr32/carta/views/Carta.fxml) define el anverso, el reverso y el borde de selección, separados de la lógica Java. |
| **CSS de JavaFX** | [`Carta.css`](src/main/resources/es/amonmed/pr32/carta/styles/Carta.css) define las esquinas, el borde de selección y el aspecto de la carta desactivada. |
| **Imagen PNG** | Dibujo del reverso, incluido como recurso dentro del `.jar`. |

## 2. Desarrollo, control de versiones y construcción

| Herramienta | Versión | Función en el proyecto |
|---|---|---|
| **IntelliJ IDEA** | 2026.2 | Entorno de desarrollo para escribir, ejecutar y depurar el código. |
| **OpenJDK** | 25 | Compila el código y ejecuta la aplicación y las pruebas. |
| **Gradle** (con wrapper) | 9.1.0 | Descarga dependencias, compila, ejecuta las pruebas y genera el `.jar`. El wrapper (`gradlew`) garantiza que todos usan la misma versión. |
| **Plugin `org.openjfx.javafxplugin`** | 0.1.0 | Añade los módulos de JavaFX a la compilación y a la ejecución. |
| **Plugin `org.javamodularity.moduleplugin`** | 2.1.0 | Permite que Gradle trabaje con `module-info.java` y que las pruebas se ejecuten en el classpath. |
| **Git** | | Guarda el historial de cambios. |
| **GitHub** | | Aloja el repositorio público y distribuye el `.jar` en la sección *Releases*. |

### Tareas de Gradle más usadas

| Tarea | Qué hace |
|---|---|
| `./gradlew run` | Abre una ventana de demostración con una carta. |
| `./gradlew test` | Ejecuta las pruebas. El informe queda en `build/reports/tests/test/index.html`. |
| `./gradlew test --tests "*CartaTest.dobleClicVoltea"` | Ejecuta una sola prueba. |
| `./gradlew jar` | Genera `build/libs/carta-component-1.0.0.jar`. |
| `./gradlew clean build` | Limpia, compila, prueba y empaqueta todo. |

## 3. Pruebas

| Herramienta | Versión | Función en el proyecto |
|---|---|---|
| **JUnit 5** (Jupiter) | 5.11.4 | Define las pruebas (`@Test`) y las comprobaciones (`assertEquals`, `assertTrue`...). |
| **JUnit Platform Launcher** | 1.11.4 | Lanza las pruebas desde Gradle. Desde Gradle 9 hay que declararlo de forma explícita. |
| **TestFX** (`testfx-core`, `testfx-junit5`) | 4.0.18 | Abre el componente en una ventana real y simula al usuario con `FxRobot`: clics, dobles clics y botón derecho. |
| **Hamcrest** | 2.2 | Librería de comparadores que TestFX necesita para compilar las búsquedas de nodos. |

Las pruebas están en [`CartaTest.java`](src/test/java/es/amonmed/pr32/carta/CartaTest.java).

## 4. Librerías y módulos de JavaFX 25

| Módulo | Uso en el proyecto |
|---|---|
| **`javafx.controls`** | Controles de interfaz. Se usa `Label` para el número y los símbolos. |
| **`javafx.fxml`** | `FXMLLoader` y la anotación `@FXML`, para cargar la vista y enlazarla con su controlador. |
| **`javafx.graphics`** | Escena, ventana, contenedores (`AnchorPane`, `StackPane`, `HBox`, `VBox`), figuras, colores, imágenes y eventos de ratón. Llega a través de `javafx.controls`. |
| **`javafx.base`** | Propiedades observables (`BooleanProperty`, `ObjectProperty`...) y sistema de eventos (`Event`, `EventType`). Llega a través de `javafx.graphics`. |
