package com.compilador.ui;

import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

/**
 * Controlador de cámara / OCR.
 *
 * Modo 1 — CÁMARA: captura fotograma de la webcam y extrae texto con OCR.
 * Modo 2 — IMAGEN: el usuario selecciona una imagen del disco y se extrae texto.
 *
 * Para el OCR usamos un proceso externo con Tesseract CLI
 * (más confiable que la librería en entornos Windows).
 */
public class CameraController {

    private final Consumer<String> onTextReceived;
    private final Consumer<Image>  onImageCaptured;
    private final Consumer<String> onError;

    // Ruta de Tesseract en Windows (instalación estándar)
    private static final String TESSERACT_PATH =
            "C:\\Program Files\\Tesseract-OCR\\tesseract.exe";

    public CameraController(Consumer<String> onTextReceived,
                            Consumer<Image>  onImageCaptured,
                            Consumer<String> onError) {
        this.onTextReceived  = onTextReceived;
        this.onImageCaptured = onImageCaptured;
        this.onError         = onError;
    }

    /**
     * Captura una imagen desde la cámara web del sistema.
     * Usa ffmpeg si está disponible, o AWT Robot como fallback.
     */
    public void capturarDeCamara() {
        new Thread(() -> {
            try {
                // Intentar con ffmpeg (si está instalado)
                File imgFile = File.createTempFile("nexus_cam_", ".jpg");
                imgFile.deleteOnExit();

                boolean capturado = capturarConFfmpeg(imgFile);

                if (!capturado) {
                    // Fallback: captura de pantalla
                    capturarPantalla(imgFile);
                }

                if (imgFile.exists() && imgFile.length() > 0) {
                    BufferedImage bi = ImageIO.read(imgFile);
                    if (bi != null) {
                        WritableImage fxImg = bufferedToWritable(bi);
                        Platform.runLater(() -> onImageCaptured.accept(fxImg));
                        procesarImagen(imgFile);
                    }
                } else {
                    Platform.runLater(() -> onError.accept(
                            "No se pudo capturar imagen. Verifica que la cámara esté conectada."));
                }

            } catch (Exception e) {
                Platform.runLater(() -> onError.accept("Error cámara: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * Procesa una imagen ya existente (seleccionada por el usuario).
     */
    public void procesarImagenDesdeArchivo(File archivo) {
        new Thread(() -> {
            try {
                BufferedImage bi = ImageIO.read(archivo);
                if (bi != null) {
                    WritableImage fxImg = bufferedToWritable(bi);
                    Platform.runLater(() -> onImageCaptured.accept(fxImg));
                }
                procesarImagen(archivo);
            } catch (Exception e) {
                Platform.runLater(() -> onError.accept("Error leyendo imagen: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * Extrae texto de la imagen usando Tesseract CLI.
     */
    private void procesarImagen(File imgFile) {
        try {
            // Tesseract output file (sin extensión, él agrega .txt)
            File outFile = File.createTempFile("nexus_ocr_", "");
            outFile.deleteOnExit();

            String tesseractExe = getTesseractPath();
            if (tesseractExe == null) {
                Platform.runLater(() -> onError.accept(
                        "Tesseract no encontrado. Instalalo desde:\n" +
                                "https://github.com/UB-Mannheim/tesseract/wiki\n" +
                                "y reinicia la aplicación."));
                return;
            }

            // Ejecutar Tesseract con soporte inglés y español
            ProcessBuilder pb = new ProcessBuilder(
                    tesseractExe,
                    imgFile.getAbsolutePath(),
                    outFile.getAbsolutePath(),
                    "-l", "eng+spa"
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            process.waitFor();

            // Leer resultado
            File txtFile = new File(outFile.getAbsolutePath() + ".txt");
            if (txtFile.exists()) {
                String texto = new String(java.nio.file.Files.readAllBytes(txtFile.toPath())).trim();
                txtFile.delete();
                if (!texto.isEmpty()) {
                    Platform.runLater(() -> onTextReceived.accept(texto));
                } else {
                    Platform.runLater(() -> onError.accept(
                            "No se encontró texto en la imagen. Intenta con una imagen más clara."));
                }
            }

        } catch (Exception e) {
            Platform.runLater(() -> onError.accept("Error OCR: " + e.getMessage()));
        }
    }

    /**
     * Captura un fotograma de la cámara usando ffmpeg.
     */
    private boolean capturarConFfmpeg(File output) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg", "-y",
                    "-f", "dshow",
                    "-i", "video=0",
                    "-frames:v", "1",
                    output.getAbsolutePath()
            );
            pb.redirectErrorStream(true);
            Process p = pb.start();
            p.waitFor();
            return output.exists() && output.length() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Captura la pantalla como fallback.
     */
    private void capturarPantalla(File output) throws IOException {
        try {
            Robot robot = new Robot();
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            Rectangle screenRect = new Rectangle(screenSize);
            BufferedImage screenshot = robot.createScreenCapture(screenRect);
            ImageIO.write(screenshot, "jpg", output);
        } catch (AWTException e) {
            throw new IOException("Error capturando pantalla: " + e.getMessage());
        }
    }

    /**
     * Busca Tesseract en rutas comunes de Windows.
     */
    private String getTesseractPath() {
        String[] rutas = {
                TESSERACT_PATH,
                "C:\\Program Files (x86)\\Tesseract-OCR\\tesseract.exe",
                "C:\\tesseract\\tesseract.exe",
                "tesseract" // Si está en el PATH del sistema
        };

        for (String ruta : rutas) {
            File f = new File(ruta);
            if (f.exists()) return ruta;
            // Intentar como comando del sistema
            if (ruta.equals("tesseract")) {
                try {
                    Process p = Runtime.getRuntime().exec("tesseract --version");
                    if (p.waitFor() == 0) return "tesseract";
                } catch (Exception ignored) {}
            }
        }
        return null;
    }

    /**
     * Verifica si Tesseract está instalado.
     */
    public static boolean isTesseractDisponible() {
        String[] rutas = {
                TESSERACT_PATH,
                "C:\\Program Files (x86)\\Tesseract-OCR\\tesseract.exe",
                "C:\\tesseract\\tesseract.exe"
        };
        for (String ruta : rutas) {
            if (new File(ruta).exists()) return true;
        }
        try {
            Process p = Runtime.getRuntime().exec("tesseract --version");
            return p.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Convierte BufferedImage a WritableImage sin SwingFXUtils */
    private WritableImage bufferedToWritable(java.awt.image.BufferedImage bi) {
        WritableImage wi = new WritableImage(bi.getWidth(), bi.getHeight());
        javafx.scene.image.PixelWriter pw = wi.getPixelWriter();
        for (int y = 0; y < bi.getHeight(); y++) {
            for (int x = 0; x < bi.getWidth(); x++) {
                pw.setArgb(x, y, bi.getRGB(x, y));
            }
        }
        return wi;
    }
}