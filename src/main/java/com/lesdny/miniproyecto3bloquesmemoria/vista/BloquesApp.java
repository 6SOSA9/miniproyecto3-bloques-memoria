package com.lesdny.miniproyecto3bloquesmemoria.vista;

import com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego;
import com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel;
import com.lesdny.miniproyecto3bloquesmemoria.modelo.PartidaGuardada;
import com.lesdny.miniproyecto3bloquesmemoria.persistencia.GestorArchivo;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.io.FileNotFoundException;
import java.io.IOException;

public class BloquesApp extends Application {

    private static final String ESTILO_BLOQUE = "-fx-font-size: 28px;";
    private static final String ESTILO_ENCONTRADO =
            "-fx-font-size: 28px; -fx-background-color: #b7e4c7;";

    private Stage stage;
    private Juego juego;
    private Button[] botones;
    private int primeroUi = -1;          // bloque volteado pendiente (solo para la vista)
    private PauseTransition pausa;

    private final GridPane tablero = new GridPane();
    private final ComboBox<Nivel> comboNivel = new ComboBox<>();
    private final Button btnNueva = new Button("Nueva partida");
    private final Button btnGuardar = new Button("Guardar partida");
    private final Button btnContinuar = new Button("Continuar partida");
    private final Label lblNivel = new Label();
    private final Label lblIntentos = new Label();
    private final Label lblParejas = new Label();
    private final Label lblMensaje = new Label();

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        comboNivel.getItems().addAll(Nivel.values());
        comboNivel.setValue(Nivel.FACIL);
        comboNivel.setConverter(new StringConverter<>() {
            @Override public String toString(Nivel n) { return n == null ? "" : nombre(n); }
            @Override public Nivel fromString(String s) { return null; }
        });

        btnNueva.setOnAction(e -> nuevaPartida());
        btnGuardar.setOnAction(e -> guardarPartida());
        btnContinuar.setOnAction(e -> continuarPartida());

        HBox barra = new HBox(10, new Label("Nivel:"), comboNivel, btnNueva, btnGuardar, btnContinuar);
        barra.setAlignment(Pos.CENTER);

        HBox estadisticas = new HBox(25, lblNivel, lblIntentos, lblParejas);
        estadisticas.setAlignment(Pos.CENTER);

        tablero.setHgap(8);
        tablero.setVgap(8);
        tablero.setAlignment(Pos.CENTER);

        VBox raiz = new VBox(15, barra, estadisticas, tablero, lblMensaje);
        raiz.setPadding(new Insets(20));
        raiz.setAlignment(Pos.CENTER);

        stage.setTitle("Bloques de memoria");
        stage.setScene(new Scene(raiz));
        nuevaPartida();
        stage.show();
    }

    // ---------- Acciones ----------

    private void nuevaPartida() {
        iniciar(new Juego(comboNivel.getValue()));
        lblMensaje.setText("Elige un bloque para empezar");
    }

    private void guardarPartida() {
        try {
            GestorArchivo.guardar(juego.aPartida());
            lblMensaje.setText("Partida guardada");
            mostrar(Alert.AlertType.INFORMATION, "Partida guardada correctamente.");
        } catch (IOException ex) {
            mostrar(Alert.AlertType.ERROR, "No se pudo guardar la partida: " + ex.getMessage());
        }
    }

    private void continuarPartida() {
        try {
            PartidaGuardada p = GestorArchivo.cargar();
            Juego recuperado = new Juego(p);     // valida el estado
            comboNivel.setValue(recuperado.getNivel());
            iniciar(recuperado);
            lblMensaje.setText("Partida recuperada. Continúa con tu siguiente intento");
        } catch (FileNotFoundException ex) {
            mostrar(Alert.AlertType.INFORMATION, "No hay una partida guardada");
        } catch (Exception ex) {
            mostrar(Alert.AlertType.ERROR,
                    "No se pudo recuperar la partida (archivo inválido o dañado). "
                            + "Puedes iniciar una partida nueva.\nDetalle: " + ex.getMessage());
        }
    }

    private void clic(int i) {
        Juego.Resultado r = juego.seleccionar(i);
        switch (r) {
            case IGNORADO -> { }
            case PRIMERO -> {
                botones[i].setText(juego.simbolo(i));
                primeroUi = i;
                lblMensaje.setText("Elige el segundo bloque");
            }
            case PAREJA -> {
                botones[i].setText(juego.simbolo(i));
                botones[i].setStyle(ESTILO_ENCONTRADO);
                botones[primeroUi].setStyle(ESTILO_ENCONTRADO);
                primeroUi = -1;
                lblMensaje.setText("¡Pareja encontrada!");
                actualizarEstado();
                if (juego.terminado()) {
                    lblMensaje.setText("¡Felicidades! Completaste el tablero");
                    mostrar(Alert.AlertType.INFORMATION,
                            "¡Lo lograste! Encontraste todas las parejas en "
                                    + juego.getIntentos() + " intentos.");
                }
            }
            case NO_PAREJA -> {
                botones[i].setText(juego.simbolo(i));
                lblMensaje.setText("No coinciden");
                pausa = new PauseTransition(Duration.seconds(1));
                pausa.setOnFinished(e -> {
                    int[] par = juego.ocultarFallo();
                    botones[par[0]].setText("?");
                    botones[par[1]].setText("?");
                    primeroUi = -1;
                    lblMensaje.setText("Elige un bloque");
                    actualizarEstado();
                });
                pausa.play();
            }
        }
        actualizarEstado();
    }

    // ---------- Apoyo ----------

    private void iniciar(Juego nuevo) {
        if (pausa != null) pausa.stop();
        juego = nuevo;
        primeroUi = -1;
        dibujar();
        actualizarEstado();
    }

    private void dibujar() {
        tablero.getChildren().clear();
        Nivel n = juego.getNivel();
        botones = new Button[n.bloques()];
        for (int i = 0; i < n.bloques(); i++) {
            Button b = new Button("?");
            b.setPrefSize(80, 80);
            b.setStyle(ESTILO_BLOQUE);
            if (juego.encontrado(i)) {          // al continuar, las parejas ya se ven
                b.setText(juego.simbolo(i));
                b.setStyle(ESTILO_ENCONTRADO);
            }
            final int idx = i;
            b.setOnAction(e -> clic(idx));
            botones[i] = b;
            tablero.add(b, i % n.columnas, i / n.columnas);
        }
        stage.sizeToScene();
    }

    private void actualizarEstado() {
        lblNivel.setText("Nivel: " + nombre(juego.getNivel()));
        lblIntentos.setText("Intentos: " + juego.getIntentos());
        lblParejas.setText("Parejas: " + juego.parejasEncontradas()
                + " / " + juego.getNivel().parejas());
        btnGuardar.setDisable(!juego.puedeGuardar());
    }

    private static String nombre(Nivel n) {
        return switch (n) {
            case FACIL -> "Fácil (2 × 4)";
            case INTERMEDIO -> "Intermedio (4 × 4)";
            case AVANZADO -> "Avanzado (4 × 6)";
        };
    }

    private void mostrar(Alert.AlertType tipo, String texto) {
        Alert a = new Alert(tipo, texto);
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}