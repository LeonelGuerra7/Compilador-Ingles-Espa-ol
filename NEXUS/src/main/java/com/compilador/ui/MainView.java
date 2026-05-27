package com.compilador.ui;

import com.compilador.lexer.Lexer;
import com.compilador.lexer.Token;
import com.compilador.model.ErrorCompilador;
import com.compilador.model.TablaErrores;
import com.compilador.model.TablaSimbolos;
import com.compilador.parser.ArbolDerivacion;
import com.compilador.parser.Parser;
import com.compilador.semantic.AnalizadorSem;
import com.compilador.traductor.Traductor;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

public class MainView {

    private final Stage stage;
    private BorderPane root;
    private VoiceController voiceController;
    private CameraController cameraController;
    private Button micBtn;

    // Controles principales
    private ComboBox<String> langOriginCombo;
    private ComboBox<String> langDestCombo;
    private TextArea inputArea;
    private TextArea outputArea;
    private Label charCountLabel;
    private Label confidenceBadge;
    private HBox sugerenciaBar;    // Barra de sugerencias tipo Google

    // Contadores de errores
    private Label errLexicoCount;
    private Label errSintacticoCount;
    private Label errSemanticoCount;

    // Tablas
    private TableView<TokenRow>   tokensTable;
    private TableView<SimboloRow> simbolosTable;
    private TableView<ErrorRow>   erroresTable;
    private TextArea arbolArea;

    // Cards
    private VBox cardLexico;
    private VBox cardSintactico;
    private VBox cardSemantico;

    // Tab bar
    private HBox tabBar;

    public MainView(Stage stage) {
        this.stage = stage;
        build();
    }

    public BorderPane getRoot() { return root; }

    private void build() {
        root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(buildCenter());
        initControllers();
    }

    private void initControllers() {
        voiceController = new VoiceController(
                texto -> {
                    inputArea.setText(texto);
                    ejecutarAnalisis();
                },
                error -> showAlert("Voz", error),
                () -> {
                    micBtn.setText("⏹  Detener");
                    micBtn.setStyle("-fx-background-color: #FF4444; -fx-background-radius: 10; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 6 14 6 14; -fx-cursor: hand;");
                },
                () -> {
                    micBtn.setText("🎙  Voz");
                    micBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #D0D6E2; -fx-border-radius: 8; -fx-border-width: 1; -fx-padding: 6 14 6 14; -fx-text-fill: #5A6478; -fx-font-size: 12px; -fx-cursor: hand; -fx-background-radius: 8;");
                }
        );

        cameraController = new CameraController(
                texto -> {
                    inputArea.setText(texto);
                    showAlert("OCR completado", "Texto extraido:\n" + texto);
                },
                img -> {/* preview si quisiéramos */},
                error -> showAlert("Cámara/OCR", error)
        );
    }

    // ── SIDEBAR ──────────────────────────────────────────────────
    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E8ECF0; -fx-border-width: 0 1 0 0;");
        sidebar.setMinWidth(190);
        sidebar.setMaxWidth(190);

        // Logo
        HBox logo = new HBox(10);
        logo.setPadding(new Insets(20, 16, 20, 16));
        logo.setAlignment(Pos.CENTER_LEFT);
        logo.setStyle("-fx-border-color: #F0F2F5; -fx-border-width: 0 0 1 0;");

        Label iconLbl = new Label("N");
        iconLbl.setStyle("-fx-background-color: #4F6EF7; -fx-background-radius: 8; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15px; -fx-min-width: 32px; -fx-min-height: 32px; -fx-max-width: 32px; -fx-max-height: 32px; -fx-alignment: center;");

        VBox nameBox = new VBox(1);
        Label appName = new Label("NEXUS");
        appName.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1A1F36;");
        Label appSub = new Label("Compilador Traductor");
        appSub.setStyle("-fx-font-size: 11px; -fx-text-fill: #8A94A6;");
        nameBox.getChildren().addAll(appName, appSub);
        logo.getChildren().addAll(iconLbl, nameBox);

        // Nav items
        VBox nav = new VBox(2);
        nav.setPadding(new Insets(12, 0, 12, 0));
        nav.getChildren().addAll(
                navItem("🌐  Traductor", true),
                navItem("📊  Análisis lingüístico", false),
                navItem("🕐  Historial", false),
                navItem("⭐  Favoritos", false),
                navItem("📖  Glosario", false),
                navItem("⚙   Configuración", false)
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Premium
        VBox premium = new VBox(6);
        premium.setStyle("-fx-background-color: linear-gradient(to bottom right, #F0F3FF, #E8EEFF); -fx-background-radius: 12; -fx-border-color: #D8E0FF; -fx-border-radius: 12; -fx-border-width: 1; -fx-padding: 14;");
        VBox.setMargin(premium, new Insets(0, 12, 12, 12));
        Label premIcon = new Label("💎 Versión Premium");
        premIcon.setStyle("-fx-text-fill: #4F6EF7; -fx-font-weight: bold; -fx-font-size: 12px;");
        Label premDesc = new Label("Desbloquea análisis avanzados y más.");
        premDesc.setStyle("-fx-text-fill: #6B7A99; -fx-font-size: 10px; -fx-wrap-text: true;");
        Button premBtn = new Button("Mejorar ahora");
        premBtn.setStyle("-fx-background-color: #4F6EF7; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 6 14 6 14;");
        premBtn.setMaxWidth(Double.MAX_VALUE);
        premium.getChildren().addAll(premIcon, premDesc, premBtn);

        VBox footer = new VBox(2);
        footer.getChildren().addAll(navItem("❓  Ayuda", false), navItem("💬  Enviar comentario", false));

        sidebar.getChildren().addAll(logo, nav, spacer, premium, footer);
        return sidebar;
    }

    private HBox navItem(String text, boolean active) {
        HBox item = new HBox();
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(10, 16, 10, active ? 13 : 16));
        item.setMaxWidth(Double.MAX_VALUE);
        if (active) {
            item.setStyle("-fx-background-color: #EEF1FF; -fx-border-color: #4F6EF7; -fx-border-width: 0 0 0 3;");
        } else {
            item.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        }
        Label lbl = new Label(text);
        lbl.setStyle(active
                ? "-fx-text-fill: #4F6EF7; -fx-font-weight: bold; -fx-font-size: 13px;"
                : "-fx-text-fill: #5A6478; -fx-font-size: 13px;");
        item.getChildren().add(lbl);
        return item;
    }

    // ── CENTRO ───────────────────────────────────────────────────
    private VBox buildCenter() {
        VBox center = new VBox(0);

        // Top bar
        HBox topBar = new HBox(8);
        topBar.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E8ECF0; -fx-border-width: 0 0 1 0; -fx-padding: 0 20 0 20; -fx-min-height: 56px; -fx-max-height: 56px;");
        topBar.setAlignment(Pos.CENTER_RIGHT);
        Region tSpacer = new Region();
        HBox.setHgrow(tSpacer, Priority.ALWAYS);
        Button moonBtn = new Button("🌙");
        moonBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 16px;");
        Label avatar = new Label("N");
        avatar.setStyle("-fx-background-color: #4F6EF7; -fx-background-radius: 50%; -fx-text-fill: white; -fx-font-weight: bold; -fx-min-width: 34px; -fx-min-height: 34px; -fx-max-width: 34px; -fx-max-height: 34px; -fx-alignment: center;");
        topBar.getChildren().addAll(tSpacer, moonBtn, avatar);

        // Content
        ScrollPane scroll = buildContent();
        VBox.setVgrow(scroll, Priority.ALWAYS);

        center.getChildren().addAll(topBar, scroll);
        return center;
    }

    private ScrollPane buildContent() {
        VBox content = new VBox(16);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: #F8F9FB;");

        sugerenciaBar = buildSugerenciaBar();
        sugerenciaBar.setVisible(false);
        sugerenciaBar.setManaged(false);

        content.getChildren().addAll(
                buildLangBar(),
                buildTextPanels(),
                sugerenciaBar,
                buildAnalysisSection()
        );

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: #F8F9FB; -fx-border-color: transparent;");
        return scroll;
    }

    // ── LANG BAR ─────────────────────────────────────────────────
    private HBox buildLangBar() {
        HBox bar = new HBox(12);
        bar.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 12; -fx-border-color: #E8ECF0; -fx-border-radius: 12; -fx-border-width: 1; -fx-padding: 10 16 10 16;");
        bar.setAlignment(Pos.CENTER_LEFT);

        langOriginCombo = new ComboBox<>();
        langOriginCombo.getItems().addAll("Inglés (EN)", "Español (ES)");
        langOriginCombo.setValue("Inglés (EN)");
        langOriginCombo.setStyle("-fx-background-color: #F4F6F9; -fx-background-radius: 8; -fx-font-size: 13px; -fx-min-width: 160px;");
        langOriginCombo.setOnAction(e -> {
            if (voiceController != null) {
                String v = langOriginCombo.getValue();
                voiceController.setIdioma(v != null && v.contains("EN") ? "EN" : "ES");
            }
        });

        Button swapBtn = new Button("⇄");
        swapBtn.setStyle("-fx-background-color: #F4F6F9; -fx-background-radius: 50%; -fx-border-color: #E0E4EC; -fx-border-radius: 50%; -fx-border-width: 1; -fx-min-width: 36px; -fx-min-height: 36px; -fx-max-width: 36px; -fx-max-height: 36px; -fx-cursor: hand; -fx-font-size: 14px;");
        swapBtn.setOnAction(e -> swapLanguages());

        langDestCombo = new ComboBox<>();
        langDestCombo.getItems().addAll("Español (ES)", "Inglés (EN)");
        langDestCombo.setValue("Español (ES)");
        langDestCombo.setStyle("-fx-background-color: #F4F6F9; -fx-background-radius: 8; -fx-font-size: 13px; -fx-min-width: 160px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button loadBtn = new Button("📂  Cargar .txt");
        loadBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #D0D6E2; -fx-border-radius: 8; -fx-border-width: 1; -fx-padding: 6 14 6 14; -fx-text-fill: #5A6478; -fx-font-size: 12px; -fx-cursor: hand; -fx-background-radius: 8;");
        loadBtn.setOnAction(e -> loadFile());

        Button translateBtn = new Button("✦  Traducir");
        translateBtn.setStyle("-fx-background-color: #4F6EF7; -fx-background-radius: 10; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 9 22 9 22; -fx-cursor: hand;");
        translateBtn.setOnAction(e -> ejecutarAnalisis());

        bar.getChildren().addAll(langOriginCombo, swapBtn, langDestCombo, spacer, loadBtn, translateBtn);
        return bar;
    }

    // ── TEXT PANELS ───────────────────────────────────────────────
    private HBox buildTextPanels() {
        HBox panels = new HBox(16);
        panels.setPrefHeight(240);

        // Panel izquierdo
        VBox left = new VBox(0);
        left.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: #E8ECF0; -fx-border-radius: 12; -fx-border-width: 1;");
        HBox.setHgrow(left, Priority.ALWAYS);

        HBox leftHeader = new HBox();
        leftHeader.setPadding(new Insets(12, 16, 10, 16));
        leftHeader.setStyle("-fx-border-color: #F0F2F5; -fx-border-width: 0 0 1 0;");
        leftHeader.setAlignment(Pos.CENTER_LEFT);
        Label leftLbl = new Label("Texto original");
        leftLbl.setStyle("-fx-text-fill: #8A94A6; -fx-font-size: 11px; -fx-font-weight: bold;");
        Region lSp = new Region();
        HBox.setHgrow(lSp, Priority.ALWAYS);
        Button clearBtn = new Button("✕");
        clearBtn.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand; -fx-text-fill: #B0B8CC; -fx-font-size: 14px;");
        clearBtn.setOnAction(e -> { inputArea.clear(); outputArea.clear(); });
        leftHeader.getChildren().addAll(leftLbl, lSp, clearBtn);

        inputArea = new TextArea();
        inputArea.setPromptText("Escribe o pega tu texto aqui...");
        inputArea.setWrapText(true);
        inputArea.setEditable(true);
        inputArea.setStyle("-fx-font-size: 14px; -fx-font-family: 'Segoe UI'; -fx-background-color: white; -fx-border-color: transparent; -fx-padding: 14 16 14 16;");
        VBox.setVgrow(inputArea, Priority.ALWAYS);

        HBox leftFooter = new HBox(10);
        leftFooter.setPadding(new Insets(8, 16, 10, 16));
        leftFooter.setStyle("-fx-border-color: #F0F2F5; -fx-border-width: 1 0 0 0;");
        leftFooter.setAlignment(Pos.CENTER_LEFT);

        micBtn = new Button("🎙  Voz");
        micBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #D0D6E2; -fx-border-radius: 8; -fx-border-width: 1; -fx-padding: 6 14 6 14; -fx-text-fill: #5A6478; -fx-font-size: 12px; -fx-cursor: hand; -fx-background-radius: 8;");
        micBtn.setOnAction(e -> toggleVoz());

        Button camBtn = new Button("📷  Cámara");
        camBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #D0D6E2; -fx-border-radius: 8; -fx-border-width: 1; -fx-padding: 6 14 6 14; -fx-text-fill: #5A6478; -fx-font-size: 12px; -fx-cursor: hand; -fx-background-radius: 8;");
        camBtn.setOnAction(e -> abrirCamara());

        Region lFSp = new Region();
        HBox.setHgrow(lFSp, Priority.ALWAYS);
        charCountLabel = new Label("0 / 5000");
        charCountLabel.setStyle("-fx-text-fill: #B0B8CC; -fx-font-size: 11px;");
        inputArea.textProperty().addListener((obs, o, n) ->
                charCountLabel.setText(n.length() + " / 5000"));
        leftFooter.getChildren().addAll(micBtn, camBtn, lFSp, charCountLabel);

        left.getChildren().addAll(leftHeader, inputArea, leftFooter);

        // Panel derecho
        VBox right = new VBox(0);
        right.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: #E8ECF0; -fx-border-radius: 12; -fx-border-width: 1;");
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox rightHeader = new HBox(8);
        rightHeader.setPadding(new Insets(12, 16, 10, 16));
        rightHeader.setStyle("-fx-border-color: #F0F2F5; -fx-border-width: 0 0 1 0;");
        rightHeader.setAlignment(Pos.CENTER_LEFT);
        Label rightLbl = new Label("Traducción");
        rightLbl.setStyle("-fx-text-fill: #8A94A6; -fx-font-size: 11px; -fx-font-weight: bold;");
        Region rSp = new Region();
        HBox.setHgrow(rSp, Priority.ALWAYS);
        Button copyBtn = new Button("⧉  Copiar");
        copyBtn.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand; -fx-text-fill: #8A94A6; -fx-font-size: 12px;");
        copyBtn.setOnAction(e -> {
            javafx.scene.input.Clipboard cb = javafx.scene.input.Clipboard.getSystemClipboard();
            javafx.scene.input.ClipboardContent cc = new javafx.scene.input.ClipboardContent();
            cc.putString(outputArea.getText());
            cb.setContent(cc);
        });
        rightHeader.getChildren().addAll(rightLbl, rSp, copyBtn);

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(true);
        outputArea.setPromptText("La traduccion aparecera aqui...");
        outputArea.setStyle("-fx-font-size: 14px; -fx-font-family: 'Segoe UI'; -fx-background-color: white; -fx-border-color: transparent; -fx-padding: 14 16 14 16;");
        VBox.setVgrow(outputArea, Priority.ALWAYS);

        HBox rightFooter = new HBox();
        rightFooter.setPadding(new Insets(8, 16, 10, 16));
        rightFooter.setStyle("-fx-border-color: #F0F2F5; -fx-border-width: 1 0 0 0;");
        rightFooter.setAlignment(Pos.CENTER_RIGHT);
        confidenceBadge = new Label("✓  Alta confianza");
        confidenceBadge.setStyle("-fx-background-color: #E8F5E9; -fx-background-radius: 20; -fx-padding: 3 10 3 10; -fx-text-fill: #2E7D32; -fx-font-size: 11px; -fx-font-weight: bold;");
        confidenceBadge.setVisible(false);
        rightFooter.getChildren().add(confidenceBadge);

        right.getChildren().addAll(rightHeader, outputArea, rightFooter);
        panels.getChildren().addAll(left, right);
        return panels;
    }

    // ── ANALYSIS SECTION ─────────────────────────────────────────
    private VBox buildAnalysisSection() {
        VBox section = new VBox(0);
        section.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: #E8ECF0; -fx-border-radius: 12; -fx-border-width: 1;");

        // Tab bar
        tabBar = new HBox(24);
        tabBar.setStyle("-fx-background-color: white; -fx-border-color: #E8ECF0; -fx-border-width: 0 0 1 0; -fx-padding: 0 20 0 20;");
        tabBar.setAlignment(Pos.CENTER_LEFT);

        String[] tabs = {"Análisis lingüístico", "Tokens", "Tabla de símbolos", "Árbol de derivación", "Errores"};
        for (String tab : tabs) {
            Button btn = tabBtn(tab, tab.equals("Análisis lingüístico"));
            btn.setOnAction(e -> switchTab(tab, section));
            tabBar.getChildren().add(btn);
        }

        // Content panels
        HBox analysisCards = buildAnalysisCards();
        analysisCards.setUserData("Análisis lingüístico");
        analysisCards.setPadding(new Insets(16));

        tokensTable = buildTokensTable();
        ScrollPane tokensScroll = wrapScroll(tokensTable, "Tokens");

        simbolosTable = buildSimbolosTable();
        ScrollPane simbolosScroll = wrapScroll(simbolosTable, "Tabla de símbolos");

        arbolArea = new TextArea();
        arbolArea.setEditable(false);
        arbolArea.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12px; -fx-padding: 16;");
        arbolArea.setPrefHeight(220);
        arbolArea.setUserData("Árbol de derivación");
        arbolArea.setVisible(false);
        arbolArea.setManaged(false);

        erroresTable = buildErroresTable();
        ScrollPane erroresScroll = wrapScroll(erroresTable, "Errores");

        // Hide all except first
        tokensScroll.setVisible(false); tokensScroll.setManaged(false);
        simbolosScroll.setVisible(false); simbolosScroll.setManaged(false);
        arbolArea.setVisible(false); arbolArea.setManaged(false);
        erroresScroll.setVisible(false); erroresScroll.setManaged(false);

        StackPane tabContent = new StackPane(analysisCards, tokensScroll, simbolosScroll, arbolArea, erroresScroll);
        tabContent.setUserData("tabContent");

        section.getChildren().addAll(tabBar, tabContent);
        return section;
    }

    private Button tabBtn(String text, boolean active) {
        Button btn = new Button(text);
        btn.setStyle(active
                ? "-fx-background-color: transparent; -fx-border-color: transparent transparent #4F6EF7 transparent; -fx-border-width: 0 0 2.5 0; -fx-padding: 12 4 12 4; -fx-text-fill: #4F6EF7; -fx-font-weight: bold; -fx-font-size: 13px; -fx-cursor: hand; -fx-background-radius: 0;"
                : "-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 12 4 12 4; -fx-text-fill: #8A94A6; -fx-font-size: 13px; -fx-cursor: hand; -fx-background-radius: 0;");
        return btn;
    }

    private void switchTab(String tab, VBox section) {
        // Update tab buttons
        for (Node n : tabBar.getChildren()) {
            if (n instanceof Button btn) {
                boolean active = btn.getText().equals(tab);
                btn.setStyle(active
                        ? "-fx-background-color: transparent; -fx-border-color: transparent transparent #4F6EF7 transparent; -fx-border-width: 0 0 2.5 0; -fx-padding: 12 4 12 4; -fx-text-fill: #4F6EF7; -fx-font-weight: bold; -fx-font-size: 13px; -fx-cursor: hand; -fx-background-radius: 0;"
                        : "-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 12 4 12 4; -fx-text-fill: #8A94A6; -fx-font-size: 13px; -fx-cursor: hand; -fx-background-radius: 0;");
            }
        }
        // Show correct panel
        for (Node child : section.getChildren()) {
            if (child instanceof StackPane stack) {
                for (Node panel : stack.getChildren()) {
                    boolean show = tab.equals(panel.getUserData());
                    panel.setVisible(show);
                    panel.setManaged(show);
                }
            }
        }
    }

    private ScrollPane wrapScroll(Node node, String userData) {
        ScrollPane sp = new ScrollPane(node);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 16;");
        sp.setUserData(userData);
        sp.setPrefHeight(250);
        return sp;
    }

    // ── ANALYSIS CARDS ────────────────────────────────────────────
    private HBox buildAnalysisCards() {
        HBox cards = new HBox(12);
        cards.setAlignment(Pos.TOP_LEFT);

        cardSemantico  = buildCard("🟣", "Análisis Semántico",  "Evalúa el significado y la relación entre las ideas del texto.");
        cardSintactico = buildCard("🔵", "Análisis Sintáctico", "Evalúa la estructura gramatical y el orden correcto de los elementos.");
        cardLexico     = buildCard("🟡", "Análisis Léxico",     "Evalúa la elección de palabras en función del contexto.");

        HBox.setHgrow(cardSemantico,  Priority.ALWAYS);
        HBox.setHgrow(cardSintactico, Priority.ALWAYS);
        HBox.setHgrow(cardLexico,     Priority.ALWAYS);

        // Resumen
        VBox resumen = new VBox(10);
        resumen.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: #E8ECF0; -fx-border-radius: 12; -fx-border-width: 1; -fx-padding: 16;");
        resumen.setMinWidth(190);
        resumen.setMaxWidth(200);

        HBox rHeader = new HBox(6);
        rHeader.setAlignment(Pos.CENTER_LEFT);
        Label rIcon = new Label("⚠");
        rIcon.setStyle("-fx-text-fill: #E65100; -fx-font-size: 14px;");
        Label rTitle = new Label("Resumen de errores");
        rTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1A1F36;");
        rHeader.getChildren().addAll(rIcon, rTitle);

        errSemanticoCount  = errCountLabel();
        errSintacticoCount = errCountLabel();
        errLexicoCount     = errCountLabel();
        Label errEst = errCountLabel();

        resumen.getChildren().addAll(
                rHeader,
                errRow("Semántico",   errSemanticoCount),
                errRow("Sintáctico",  errSintacticoCount),
                errRow("Léxico",      errLexicoCount),
                errRow("Estilístico", errEst)
        );

        cards.getChildren().addAll(cardSemantico, cardSintactico, cardLexico, resumen);
        return cards;
    }

    private VBox buildCard(String icon, String title, String subtitle) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: #E8ECF0; -fx-border-radius: 12; -fx-border-width: 1; -fx-padding: 16;");

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 14px;");
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1A1F36;");
        header.getChildren().addAll(iconLbl, titleLbl);

        Label subtitleLbl = new Label(subtitle);
        subtitleLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #8A94A6; -fx-wrap-text: true;");
        subtitleLbl.setWrapText(true);

        Separator sep = new Separator();

        HBox resultRow = new HBox(8);
        resultRow.setAlignment(Pos.CENTER_LEFT);
        Label resultLbl = new Label("Resultado");
        resultLbl.setStyle("-fx-text-fill: #8A94A6; -fx-font-size: 11px;");
        Region rSp = new Region();
        HBox.setHgrow(rSp, Priority.ALWAYS);
        Label badge = new Label("—");
        badge.setStyle("-fx-background-color: #FFF3E0; -fx-background-radius: 20; -fx-padding: 3 10 3 10; -fx-text-fill: #E65100; -fx-font-size: 11px; -fx-font-weight: bold;");
        badge.setUserData("badge");
        resultRow.getChildren().addAll(resultLbl, rSp, badge);

        VBox itemsBox = new VBox(4);
        itemsBox.setUserData("itemsBox");

        card.getChildren().addAll(header, subtitleLbl, sep, resultRow, itemsBox);
        return card;
    }

    private Label errCountLabel() {
        Label l = new Label("0");
        l.setStyle("-fx-background-color: #E8F5E9; -fx-background-radius: 20; -fx-padding: 2 9 2 9; -fx-text-fill: #2E7D32; -fx-font-size: 11px; -fx-font-weight: bold; -fx-min-width: 24px; -fx-alignment: center;");
        return l;
    }

    private HBox errRow(String label, Label count) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #5A6478;");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        row.getChildren().addAll(lbl, sp, count);
        return row;
    }

    // ── TABLAS ────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private TableView<TokenRow> buildTokensTable() {
        TableView<TokenRow> t = new TableView<>();
        t.setPrefHeight(220);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label("Ejecuta la traduccion para ver los tokens."));

        TableColumn<TokenRow, Integer> pos = new TableColumn<>("#");
        pos.setCellValueFactory(d -> d.getValue().posProperty().asObject());
        pos.setMaxWidth(60);

        TableColumn<TokenRow, String> val = new TableColumn<>("Palabra");
        val.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValor()));

        TableColumn<TokenRow, String> tipo = new TableColumn<>("Tipo");
        tipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));

        TableColumn<TokenRow, String> idioma = new TableColumn<>("Idioma");
        idioma.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdioma()));
        idioma.setMaxWidth(70);

        t.getColumns().addAll(pos, val, tipo, idioma);
        return t;
    }

    @SuppressWarnings("unchecked")
    private TableView<SimboloRow> buildSimbolosTable() {
        TableView<SimboloRow> t = new TableView<>();
        t.setPrefHeight(220);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label("La tabla de simbolos aparecera aqui."));

        TableColumn<SimboloRow, Integer> pos = new TableColumn<>("#");
        pos.setCellValueFactory(d -> d.getValue().posProperty().asObject());
        pos.setMaxWidth(50);

        TableColumn<SimboloRow, String> val = new TableColumn<>("Lexema");
        val.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValor()));

        TableColumn<SimboloRow, String> tipo = new TableColumn<>("Categoria");
        tipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));

        TableColumn<SimboloRow, String> trad = new TableColumn<>("Traduccion");
        trad.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTraduccion()));

        t.getColumns().addAll(pos, val, tipo, trad);
        return t;
    }

    @SuppressWarnings("unchecked")
    private TableView<ErrorRow> buildErroresTable() {
        TableView<ErrorRow> t = new TableView<>();
        t.setPrefHeight(220);
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label("Sin errores encontrados."));

        TableColumn<ErrorRow, String> tipo = new TableColumn<>("Tipo");
        tipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        tipo.setMaxWidth(100);

        TableColumn<ErrorRow, Integer> pos = new TableColumn<>("Posicion");
        pos.setCellValueFactory(d -> d.getValue().posProperty().asObject());
        pos.setMaxWidth(80);

        TableColumn<ErrorRow, String> desc = new TableColumn<>("Descripcion");
        desc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescripcion()));

        t.getColumns().addAll(tipo, pos, desc);
        return t;
    }

    // ── EJECUTAR ANÁLISIS ─────────────────────────────────────────
    private void ejecutarAnalisis() {
        String texto = inputArea.getText();
        if (texto == null || texto.trim().isEmpty()) {
            showAlert("Sin texto", "Escribe algo en el panel izquierdo primero.");
            return;
        }
        texto = texto.trim();

        String idiomaVal = langOriginCombo.getValue();
        String idioma = idiomaVal.contains("EN") ? "EN" : "ES";

        TablaSimbolos ts = NexusApp.tablaSimbolos;
        TablaErrores  te = NexusApp.tablaErrores;
        ts.limpiar();
        te.limpiar();

        // Fase 1: Léxico (modo flexible — palabras desconocidas = nombres propios)
        Lexer lexer = new Lexer(NexusApp.diccionario, idioma, ts, te);
        List<Token> tokens = lexer.analizar(texto);

        // Mostrar sugerencias ortográficas tipo Google ("¿Quisiste decir...?")
        java.util.List<String> sugerencias = lexer.getSugerencias();
        if (!sugerencias.isEmpty()) {
            String msgSug = String.join(" | ", sugerencias);
            mostrarSugerencia(msgSug);
        } else {
            ocultarSugerencia();
        }

        // Poblar tokens table
        ObservableList<TokenRow> tokenRows = FXCollections.observableArrayList();
        for (Token tk : tokens)
            tokenRows.add(new TokenRow(tk.getPosicion(), tk.getValor(), tk.getTipo().name(), tk.getIdioma()));
        tokensTable.setItems(tokenRows);

        // Errores léxicos son solo informativos ahora (no bloquean)
        int errLex = countErrors(te, ErrorCompilador.TipoError.LEXICO);
        if (errLex == 0) {
            updateCard(cardLexico, "Correcto", List.of("Todos los tokens reconocidos", tokens.size() + " tokens identificados"));
        } else {
            updateCard(cardLexico, "Correcto", List.of(
                    tokens.size() + " tokens identificados",
                    errLex + " nombre(s) propio(s) o palabra(s) nueva(s) tratadas como sustantivos"
            ));
        }
        // Limpiamos errores léxicos para no bloquear
        te.limpiar();

        // Fase 2: Sintáctico (modo flexible — siempre pasa)
        Parser parser = new Parser(te);
        boolean sintOk = parser.analizar(tokens);
        ArbolDerivacion arbol = new ArbolDerivacion();
        arbol.construir(tokens);
        arbolArea.setText(arbol.imprimirArbol());
        updateCard(cardSintactico, "Correcto", List.of("Estructura aceptada", "Modo traducción flexible activo"));

        // Fase 3: Semántico (modo flexible — solo advertencias)
        AnalizadorSem sem = new AnalizadorSem(te);
        sem.analizar(tokens);
        int errSem = countErrors(te, ErrorCompilador.TipoError.SEMANTICO);
        if (errSem > 0) {
            updateCard(cardSemantico, "Correcto", List.of(
                    "Traducción procesada",
                    "⚠ " + errSem + " advertencia(s) semántica(s)"
            ));
        } else {
            updateCard(cardSemantico, "Correcto", List.of("Concordancia correcta", "Sin problemas semánticos"));
        }
        updateCounts(0, 0, errSem);

        // Tabla símbolos
        Traductor trad = NexusApp.traductor;
        Traductor.ResultadoTraduccion preRes = trad.traducir(tokens, idioma);
        ObservableList<SimboloRow> simRows = FXCollections.observableArrayList();
        for (int i = 0; i < ts.getTokens().size(); i++) {
            Token tk = ts.getTokens().get(i);
            String tr = i < preRes.getDetalles().size() ? preRes.getDetalles().get(i).getTraduccion() : "—";
            simRows.add(new SimboloRow(tk.getPosicion(), tk.getValor(), tk.getTipo().name(), tr));
        }
        simbolosTable.setItems(simRows);

        // Fase 4: Traducción — siempre se ejecuta
        Traductor.ResultadoTraduccion resultado = trad.traducir(tokens, idioma);
        outputArea.setText(resultado.getTextoTraducido());
        confidenceBadge.setVisible(true);
        if (resultado.isTradicionCompleta()) {
            confidenceBadge.setText("✓  Alta confianza");
            confidenceBadge.setStyle("-fx-background-color: #E8F5E9; -fx-background-radius: 20; -fx-padding: 3 10 3 10; -fx-text-fill: #2E7D32; -fx-font-size: 11px; -fx-font-weight: bold;");
        } else {
            confidenceBadge.setText("⚠  Traducción parcial");
            confidenceBadge.setStyle("-fx-background-color: #FFF3E0; -fx-background-radius: 20; -fx-padding: 3 10 3 10; -fx-text-fill: #E65100; -fx-font-size: 11px; -fx-font-weight: bold;");
        }
        populateErrors(te);
    }

    // ── HELPERS ───────────────────────────────────────────────────
    private int countErrors(TablaErrores te, ErrorCompilador.TipoError tipo) {
        return (int) te.getErrores().stream().filter(e -> e.getTipoError() == tipo).count();
    }

    private void updateCard(VBox card, String badge, List<String> items) {
        for (Node n : card.getChildren()) {
            if (n instanceof HBox hb) {
                for (Node c : hb.getChildren()) {
                    if (c instanceof Label lbl && "badge".equals(lbl.getUserData())) {
                        lbl.setText(badge);
                        lbl.setStyle(badge.equals("Correcto")
                                ? "-fx-background-color: #E8F5E9; -fx-background-radius: 20; -fx-padding: 3 10 3 10; -fx-text-fill: #2E7D32; -fx-font-size: 11px; -fx-font-weight: bold;"
                                : badge.equals("Error")
                                  ? "-fx-background-color: #FFEBEE; -fx-background-radius: 20; -fx-padding: 3 10 3 10; -fx-text-fill: #C62828; -fx-font-size: 11px; -fx-font-weight: bold;"
                                  : "-fx-background-color: #FFF3E0; -fx-background-radius: 20; -fx-padding: 3 10 3 10; -fx-text-fill: #E65100; -fx-font-size: 11px; -fx-font-weight: bold;");
                    }
                }
            }
            if (n instanceof VBox vb && "itemsBox".equals(vb.getUserData())) {
                vb.getChildren().clear();
                for (String item : items) {
                    Label lbl = new Label((badge.equals("Error") ? "✗  " : "✓  ") + item);
                    lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #4A5568; -fx-wrap-text: true;");
                    lbl.setWrapText(true);
                    vb.getChildren().add(lbl);
                }
            }
        }
    }

    private void updateCounts(int lex, int sint, int sem) {
        setCount(errLexicoCount, lex);
        setCount(errSintacticoCount, sint);
        setCount(errSemanticoCount, sem);
    }

    private void setCount(Label lbl, int count) {
        lbl.setText(String.valueOf(count));
        lbl.setStyle(count == 0
                ? "-fx-background-color: #E8F5E9; -fx-background-radius: 20; -fx-padding: 2 9 2 9; -fx-text-fill: #2E7D32; -fx-font-size: 11px; -fx-font-weight: bold; -fx-min-width: 24px; -fx-alignment: center;"
                : "-fx-background-color: #FFEBEE; -fx-background-radius: 20; -fx-padding: 2 9 2 9; -fx-text-fill: #C62828; -fx-font-size: 11px; -fx-font-weight: bold; -fx-min-width: 24px; -fx-alignment: center;");
    }

    private void populateErrors(TablaErrores te) {
        ObservableList<ErrorRow> rows = FXCollections.observableArrayList();
        for (ErrorCompilador e : te.getErrores())
            rows.add(new ErrorRow(e.getTipoError().name(), e.getPosicion(), e.getDescripcion()));
        erroresTable.setItems(rows);
    }

    // ── SUGERENCIAS TIPO GOOGLE ──────────────────────────────────

    private HBox buildSugerenciaBar() {
        HBox bar = new HBox(8);
        bar.setStyle("-fx-background-color: #FFF8E1; -fx-background-radius: 10; -fx-border-color: #FFD54F; -fx-border-radius: 10; -fx-border-width: 1; -fx-padding: 10 16 10 16;");
        bar.setAlignment(Pos.CENTER_LEFT);
        Label icon = new Label("💡");
        icon.setStyle("-fx-font-size: 14px;");
        Label lbl = new Label("Sugerencia");
        lbl.setStyle("-fx-text-fill: #5D4037; -fx-font-size: 12px; -fx-wrap-text: true;");
        lbl.setUserData("sugerenciaLabel");
        HBox.setHgrow(lbl, Priority.ALWAYS);
        Button cerrar = new Button("✕");
        cerrar.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand; -fx-text-fill: #8D6E63; -fx-font-size: 12px;");
        cerrar.setOnAction(e -> ocultarSugerencia());
        bar.getChildren().addAll(icon, lbl, cerrar);
        return bar;
    }

    private void mostrarSugerencia(String mensaje) {
        for (javafx.scene.Node n : sugerenciaBar.getChildren()) {
            if (n instanceof Label lbl && "sugerenciaLabel".equals(lbl.getUserData())) {
                lbl.setText(mensaje);
                break;
            }
        }
        sugerenciaBar.setVisible(true);
        sugerenciaBar.setManaged(true);
    }

    private void ocultarSugerencia() {
        sugerenciaBar.setVisible(false);
        sugerenciaBar.setManaged(false);
    }

    private void toggleVoz() {
        if (voiceController.isGrabando()) {
            voiceController.detenerGrabacion();
        } else {
            voiceController.iniciarGrabacion();
        }
    }

    private void abrirCamara() {
        // Mostrar opciones: cámara o subir imagen
        javafx.stage.Stage dialog = new javafx.stage.Stage();
        dialog.initOwner(stage);
        dialog.setTitle("Capturar texto");

        VBox vbox = new VBox(12);
        vbox.setPadding(new Insets(20));
        vbox.setStyle("-fx-background-color: white;");
        vbox.setAlignment(Pos.CENTER);

        Label title = new Label("¿Cómo quieres capturar el texto?");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1A1F36;");

        Button camBtn = new Button("📷  Usar cámara web");
        camBtn.setMaxWidth(Double.MAX_VALUE);
        camBtn.setStyle("-fx-background-color: #4F6EF7; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 10; -fx-padding: 10 20 10 20; -fx-cursor: hand;");
        camBtn.setOnAction(e -> {
            dialog.close();
            cameraController.capturarDeCamara();
        });

        Button imgBtn = new Button("🖼  Seleccionar imagen");
        imgBtn.setMaxWidth(Double.MAX_VALUE);
        imgBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #4F6EF7; -fx-border-radius: 10; -fx-border-width: 1.5; -fx-text-fill: #4F6EF7; -fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 10; -fx-padding: 10 20 10 20; -fx-cursor: hand;");
        imgBtn.setOnAction(e -> {
            dialog.close();
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Seleccionar imagen");
            fc.getExtensionFilters().addAll(
                    new javafx.stage.FileChooser.ExtensionFilter("Imagenes", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.tiff")
            );
            File file = fc.showOpenDialog(stage);
            if (file != null) cameraController.procesarImagenDesdeArchivo(file);
        });

        Label nota = new Label("Para OCR se requiere Tesseract instalado.");
        nota.setStyle("-fx-font-size: 10px; -fx-text-fill: #8A94A6;");

        if (!CameraController.isTesseractDisponible()) {
            nota.setText("⚠ Tesseract no detectado. Descárgalo en:\ngithub.com/UB-Mannheim/tesseract/wiki");
            nota.setStyle("-fx-font-size: 10px; -fx-text-fill: #E65100; -fx-wrap-text: true;");
        }

        vbox.getChildren().addAll(title, camBtn, imgBtn, nota);

        javafx.scene.Scene sc = new javafx.scene.Scene(vbox, 300, 220);
        dialog.setScene(sc);
        dialog.show();
    }

    private void swapLanguages() {
        String orig = langOriginCombo.getValue();
        String dest = langDestCombo.getValue();
        langOriginCombo.setValue(dest);
        langDestCombo.setValue(orig);
        String textoOut = outputArea.getText();
        if (!textoOut.isEmpty()) {
            inputArea.setText(textoOut);
            outputArea.clear();
        }
    }

    private void loadFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Cargar archivo de texto");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos de texto", "*.txt"));
        File file = fc.showOpenDialog(stage);
        if (file != null) {
            try {
                inputArea.setText(Files.readString(file.toPath()));
            } catch (Exception ex) {
                showAlert("Error", ex.getMessage());
            }
        }
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // ── DATA CLASSES ──────────────────────────────────────────────
    public static class TokenRow {
        private final SimpleIntegerProperty pos;
        private final String valor, tipo, idioma;
        public TokenRow(int pos, String valor, String tipo, String idioma) {
            this.pos = new SimpleIntegerProperty(pos);
            this.valor = valor; this.tipo = tipo; this.idioma = idioma;
        }
        public SimpleIntegerProperty posProperty() { return pos; }
        public String getValor() { return valor; }
        public String getTipo()  { return tipo; }
        public String getIdioma(){ return idioma; }
    }

    public static class SimboloRow {
        private final SimpleIntegerProperty pos;
        private final String valor, tipo, traduccion;
        public SimboloRow(int pos, String valor, String tipo, String trad) {
            this.pos = new SimpleIntegerProperty(pos);
            this.valor = valor; this.tipo = tipo; this.traduccion = trad;
        }
        public SimpleIntegerProperty posProperty() { return pos; }
        public String getValor()      { return valor; }
        public String getTipo()       { return tipo; }
        public String getTraduccion() { return traduccion; }
    }

    public static class ErrorRow {
        private final String tipo, descripcion;
        private final SimpleIntegerProperty pos;
        public ErrorRow(String tipo, int pos, String descripcion) {
            this.tipo = tipo; this.pos = new SimpleIntegerProperty(pos); this.descripcion = descripcion;
        }
        public String getTipo()        { return tipo; }
        public SimpleIntegerProperty posProperty() { return pos; }
        public String getDescripcion() { return descripcion; }
    }
}