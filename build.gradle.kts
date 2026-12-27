import org.javamodularity.moduleplugin.extensions.CompileTestModuleOptions
import org.javamodularity.moduleplugin.extensions.TestModuleOptions

plugins {
    java
    application
    id("org.javamodularity.moduleplugin") version "2.1.0"
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "com.example"
version = "1.0.0"

repositories {
    mavenCentral()
}


java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

application {
    mainModule.set("es.amonmed.pr32.carta")
    mainClass.set("es.amonmed.pr32.carta.HelloApplication")
    applicationDefaultJvmArgs = listOf("--enable-native-access=javafx.graphics")
}

val javafxSdk = "C:\\Java\\JavaFx-SDK-25"

javafx {
    sdk = javafxSdk
    modules = listOf("javafx.controls", "javafx.fxml")
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.testfx:testfx-core:4.0.18")
    testImplementation("org.testfx:testfx-junit5:4.0.18")
    //TestFX usa Hamcrest en su API, pero no lo trae incluido.
    testImplementation("org.hamcrest:hamcrest:2.2")
    //Gradle 9 ya no añade el lanzador de JUnit por su cuenta.
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

//Las pruebas van en el classpath y JavaFX como módulos: así TestFX puede acceder a sus clases internas.
tasks.compileTestJava {
    extensions.configure<CompileTestModuleOptions> { isCompileOnClasspath = true }
}

tasks.test {
    extensions.configure<TestModuleOptions> { runOnClasspath = true }
    useJUnitPlatform()
    jvmArgs(
        "--module-path", "$javafxSdk\\lib",
        "--add-modules", "javafx.controls,javafx.fxml",
        "--enable-native-access=javafx.graphics",
        "--add-opens", "javafx.graphics/com.sun.javafx.application=ALL-UNNAMED",
        "--add-opens", "javafx.graphics/com.sun.javafx.scene=ALL-UNNAMED",
        "--add-opens", "javafx.graphics/com.sun.javafx.scene.traversal=ALL-UNNAMED",
        "--add-opens", "javafx.graphics/javafx.scene=ALL-UNNAMED",
        "--add-opens", "javafx.controls/com.sun.javafx.scene.control=ALL-UNNAMED",
        "--add-opens", "javafx.base/com.sun.javafx.event=ALL-UNNAMED"
    )
    testLogging { events("passed", "failed", "skipped") }
}
