package mx.unam.poo.aplicacionEjemplo.mvcjavafx.util;

import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.*;

public class ImageCache {
    private static final int MAX_CACHE_SIZE = 200;
    private static final int IMAGE_SIZE_PLACEHOLDER = 200;
    private static final int IMAGE_SIZE_STANDARD = 140;

    private static final Map<String, Image> cache = Collections.synchronizedMap(
            new LinkedHashMap<String, Image>(MAX_CACHE_SIZE, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Image> eldest) {
                    return size() > MAX_CACHE_SIZE;
                }
            }
    );

    private static final Image PLACEHOLDER = crearPlaceholder();

    public interface ImageListaCallback {
        void onComplete(Image imagen);

        void onError();
    }

    public static void getImagenAsincrono(String url, final ImageListaCallback callback) {
        if (url == null || url.isEmpty()) {
            Platform.runLater(callback::onError);
            return;
        }

        Image cached = cache.get(url);
        if (cached != null) {
            Platform.runLater(() -> callback.onComplete(cached));
            return;
        }

        if (esImagenWebp(url)) {
            cargarWebpAsincrono(url, callback);
            return;
        }

        cargarImagenEstandarAsincrono(url, callback);
    }

    private static void cargarImagenEstandarAsincrono(String url, ImageListaCallback callback) {
        EjecutorTareas.ejecutarAsync(
                () -> {
                    Image img = new Image(url, IMAGE_SIZE_STANDARD, IMAGE_SIZE_STANDARD, true, true, false);
                    if (img.isError()) {
                        throw new RuntimeException("Error loading image");
                    }
                    cache.put(url, img);
                    return img;
                },
                callback::onComplete,
                e -> callback.onError()
        );
    }

    private static void cargarWebpAsincrono(String url, ImageListaCallback callback) {
        EjecutorTareas.ejecutarAsync(
                () -> {
                    Image img = leerImagenWebp(url);
                    if (img == null) {
                        img = getPlaceholder();
                    }
                    cache.put(url, img);
                    return img;
                },
                callback::onComplete,
                e -> callback.onError()
        );
    }

    public static void limpiarCache() {
        cache.clear();
    }

    public static void precargarImagenes(List<String> urls) {
        for (String url : urls) {
            if (url == null || url.isEmpty()) {
                continue;
            }
            Image cached = cache.get(url);
            if (cached != null) {
                continue;
            }
            getImagenAsincrono(url, new ImageListaCallback() {
                @Override public void onComplete(Image imagen) {}
                @Override public void onError() {}
            });
        }
    }

    private static Image leerImagenWebp(String urlStr) {
        HttpURLConnection conn = null;
        ImageInputStream iis = null;

        try {
            URL url = new URI(urlStr).toURL();
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Accept", "image/*,*/*");

            int responseCode = conn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return null;
            }

            byte[] imageBytes;
            try (InputStream rawIs = conn.getInputStream()) {
                imageBytes = rawIs.readAllBytes();
            }

            iis = ImageIO.createImageInputStream(new ByteArrayInputStream(imageBytes));
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (!readers.hasNext()) {
                return null;
            }

            ImageReader reader = readers.next();
            reader.setInput(iis, true);

            BufferedImage bi = reader.read(0);
            if (bi == null) {
                return null;
            }

            WritableImage wi = new WritableImage(bi.getWidth(), bi.getHeight());
            SwingFXUtils.toFXImage(bi, wi);

            reader.dispose();
            return wi;

        } catch (Exception e) {
            return null;
        } finally {
            try {
                if (iis != null) iis.close();
                if (conn != null) conn.disconnect();
            } catch (Exception ignored) {
            }
        }
    }

    public static Image getPlaceholder() {
        return PLACEHOLDER;
    }

    private static Image crearPlaceholder() {
        WritableImage img = new WritableImage(IMAGE_SIZE_PLACEHOLDER, IMAGE_SIZE_PLACEHOLDER);
        PixelWriter writer = img.getPixelWriter();
        Color bg = Color.web("#F1F5F9");
        Color iconColor = Color.web("#CBD5E1");

        for (int y = 0; y < IMAGE_SIZE_PLACEHOLDER; y++) {
            for (int x = 0; x < IMAGE_SIZE_PLACEHOLDER; x++) {
                writer.setColor(x, y, bg);
            }
        }

        int cx = IMAGE_SIZE_PLACEHOLDER / 2;
        int cy = IMAGE_SIZE_PLACEHOLDER / 2;

        for (int y = cy - 30; y < cy + 30; y++) {
            for (int x = cx - 40; x < cx + 40; x++) {
                if (y >= 0 && y < IMAGE_SIZE_PLACEHOLDER && x >= 0 && x < IMAGE_SIZE_PLACEHOLDER) {
                    writer.setColor(x, y, iconColor);
                }
            }
        }

        for (int y = cy - 50; y < cy + 50; y++) {
            for (int x = cx - 5; x < cx + 5; x++) {
                if (y >= 0 && y < IMAGE_SIZE_PLACEHOLDER && x >= 0 && x < IMAGE_SIZE_PLACEHOLDER) {
                    writer.setColor(x, y, iconColor);
                }
            }
        }

        for (int y = cy - 5; y < cy + 5; y++) {
            for (int x = cx - 50; x < cx + 50; x++) {
                if (y >= 0 && y < IMAGE_SIZE_PLACEHOLDER && x >= 0 && x < IMAGE_SIZE_PLACEHOLDER) {
                    writer.setColor(x, y, iconColor);
                }
            }
        }

        return img;
    }

    private static boolean esImagenWebp(String url) {
        String lower = url.toLowerCase();
        return lower.endsWith(".webp") || lower.contains(".webp?");
    }
}
