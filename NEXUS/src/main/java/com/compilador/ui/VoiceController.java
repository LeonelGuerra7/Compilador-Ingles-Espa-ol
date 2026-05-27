package com.compilador.ui;

import javafx.application.Platform;

import javax.sound.sampled.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.function.Consumer;

/**
 * VoiceController — Reconocimiento de voz usando Google Speech API (gratuita).
 * No requiere API key. Usa el endpoint público de Google Chrome.
 * Requiere conexión a internet.
 */
public class VoiceController {

    private boolean grabando = false;
    private Thread hiloGrabacion;
    private TargetDataLine microphone;
    private ByteArrayOutputStream audioBuffer;
    private String idioma = "es-GT"; // Por defecto español Guatemala

    private final Consumer<String> onTextReceived;
    private final Consumer<String> onError;
    private final Runnable onStart;
    private final Runnable onStop;

    public VoiceController(Consumer<String> onTextReceived,
                           Consumer<String> onError,
                           Runnable onStart,
                           Runnable onStop) {
        this.onTextReceived = onTextReceived;
        this.onError        = onError;
        this.onStart        = onStart;
        this.onStop         = onStop;
    }

    public void setIdioma(String idioma) {
        // "EN" → "en-US", "ES" → "es-GT"
        this.idioma = idioma.equalsIgnoreCase("EN") ? "en-US" : "es-GT";
    }

    public void iniciarGrabacion() {
        if (grabando) return;
        grabando = true;

        hiloGrabacion = new Thread(() -> {
            try {
                AudioFormat format = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        16000, 16, 1, 2, 16000, false
                );

                DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
                if (!AudioSystem.isLineSupported(info)) {
                    Platform.runLater(() -> onError.accept("Micrófono no disponible."));
                    grabando = false;
                    return;
                }

                microphone = (TargetDataLine) AudioSystem.getLine(info);
                microphone.open(format);
                microphone.start();

                Platform.runLater(onStart);

                audioBuffer = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];

                while (grabando) {
                    int bytesRead = microphone.read(buffer, 0, buffer.length);
                    if (bytesRead > 0) audioBuffer.write(buffer, 0, bytesRead);
                }

                microphone.stop();
                microphone.close();

                procesarAudio(audioBuffer.toByteArray(), format);

            } catch (Exception e) {
                Platform.runLater(() -> onError.accept("Error micrófono: " + e.getMessage()));
                grabando = false;
            }
        });

        hiloGrabacion.setDaemon(true);
        hiloGrabacion.start();
    }

    public void detenerGrabacion() {
        grabando = false;
        Platform.runLater(onStop);
    }

    private void procesarAudio(byte[] audioData, AudioFormat format) {
        try {
            // Guardar WAV temporal
            File wavFile = File.createTempFile("nexus_voz_", ".wav");
            wavFile.deleteOnExit();

            try (AudioInputStream ais = new AudioInputStream(
                    new ByteArrayInputStream(audioData),
                    format,
                    audioData.length / format.getFrameSize())) {
                AudioSystem.write(ais, AudioFileFormat.Type.WAVE, wavFile);
            }

            // Enviar a Google Speech API
            String texto = enviarAGoogle(wavFile);

            if (texto != null && !texto.isBlank()) {
                Platform.runLater(() -> onTextReceived.accept(texto.trim()));
            } else {
                Platform.runLater(() -> onError.accept(
                        "No se reconoció el audio. Habla más claro y cerca del micrófono."));
            }

            wavFile.delete();

        } catch (Exception e) {
            Platform.runLater(() -> onError.accept("Error procesando audio: " + e.getMessage()));
        }
    }

    /**
     * Envía el audio WAV a la API pública de Google Speech (la misma que usa Chrome).
     * Gratuita, sin API key, hasta ~50 requests por día.
     */
    private String enviarAGoogle(File wavFile) {
        try {
            // Leer bytes del WAV
            byte[] audioBytes = java.nio.file.Files.readAllBytes(wavFile.toPath());

            // URL de Google Speech API pública
            String urlStr = "https://www.google.com/speech-api/v2/recognize" +
                    "?output=json" +
                    "&lang=" + idioma +
                    "&key=AIzaSyBOti4mM-6x9WDnZIjIeyEU21OpBXqWBgw"; // key pública de Chrome

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "audio/l16; rate=16000");
            conn.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);

            // Enviar audio (saltamos el header WAV, solo enviamos PCM raw)
            // El header WAV son 44 bytes
            try (OutputStream os = conn.getOutputStream()) {
                os.write(audioBytes, 44, audioBytes.length - 44);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                return null;
            }

            // Leer respuesta
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            // Parsear JSON de Google: {"result":[{"alternative":[{"transcript":"texto aquí"}]}]}
            return extraerTranscript(response.toString());

        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extrae el texto del JSON de respuesta de Google.
     * Ejemplo: {"result":[{"alternative":[{"transcript":"hola mundo","confidence":0.9}]}]}
     */
    private String extraerTranscript(String json) {
        try {
            // Buscar "transcript":"..."
            String key = "\"transcript\":\"";
            int idx = json.indexOf(key);
            if (idx == -1) return null;

            int start = idx + key.length();
            int end = json.indexOf("\"", start);
            if (end == -1) return null;

            return json.substring(start, end);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isGrabando() { return grabando; }
}