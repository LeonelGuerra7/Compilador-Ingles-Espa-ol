package com.compilador.ui;

import com.compilador.lexer.TokenType;
import com.compilador.model.TablaErrores;
import com.compilador.model.TablaSimbolos;
import com.compilador.traductor.Traductor;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Map;

public class NexusApp extends Application {

    // Recursos compartidos entre toda la app
    public static Map<String, TokenType> diccionario;
    public static TablaSimbolos tablaSimbolos;
    public static TablaErrores  tablaErrores;
    public static Traductor     traductor;

    @Override
    public void start(Stage primaryStage) {
        // Inicializar recursos
        diccionario    = Traductor.getDiccionarioTokens();
        tablaSimbolos  = new TablaSimbolos();
        tablaErrores   = new TablaErrores();
        traductor      = new Traductor();

        // Construir la ventana principal
        MainView mainView = new MainView(primaryStage);
        Scene scene = new Scene(mainView.getRoot(), 1280, 800);

        // Cargar CSS
        String css = getClass()
                .getResource("/com/compilador/ui/nexus.css")
                .toExternalForm();
        scene.getStylesheets().add(css);

        primaryStage.setTitle("NEXUS — Compilador Traductor");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
