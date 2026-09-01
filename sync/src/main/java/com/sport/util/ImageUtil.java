package com.sport.util;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.Locale;

/**
 * Reads and validates uploaded images for venue listings.
 * Only .jpeg / .jpg / .png files are accepted (checked by extension AND magic
 * bytes). Images are downscaled (max 640px on the long edge) and JPEG-compressed
 * so the resulting base64 string stays well under Firestore's per-document limit
 * and loads instantly in the UI.
 */
public final class ImageUtil {

    public static final long MAX_INPUT_BYTES = 8L * 1024 * 1024; // 8 MB source
    private static final int MAX_DIMENSION = 640;

    private ImageUtil() {
    }

    /** True if the filename has an allowed extension (.jpg/.jpeg/.png). */
    public static boolean hasAllowedExtension(String name) {
        if (name == null) {
            return false;
        }
        String lower = name.trim().toLowerCase(Locale.ROOT);
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png");
    }

    /** True if the leading bytes match the JPEG or PNG magic numbers. */
    public static boolean isRealImage(File file) {
        try {
            byte[] head = new byte[8];
            int read;
            try (java.io.InputStream in = Files.newInputStream(file.toPath())) {
                read = in.read(head);
            }
            if (read < 3) {
                return false;
            }
            // JPEG: FF D8 FF
            boolean jpeg = (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF;
            // PNG: 89 50 4E 47 0D 0A 1A 0A
            boolean png = (head[0] & 0xFF) == 0x89 && (head[1] & 0xFF) == 0x50
                    && (head[2] & 0xFF) == 0x4E && (head[3] & 0xFF) == 0x47;
            return jpeg || png;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validates and encodes a chosen file to a compact "data:image/jpeg;base64,.."
     * string. Returns null on any validation/IO failure (caller shows the reason
     * via {@link #lastError}).
     */
    public static String encode(File file) {
        lastError = null;

        if (file == null) {
            lastError = "No file selected.";
            return null;
        }
        if (!hasAllowedExtension(file.getName())) {
            lastError = "Only .jpeg, .jpg or .png files are accepted.";
            return null;
        }
        if (file.length() > MAX_INPUT_BYTES) {
            lastError = "Image is too large (max 8 MB).";
            return null;
        }
        if (!isRealImage(file)) {
            lastError = "File is not a valid JPG or PNG image.";
            return null;
        }

        try {
            BufferedImage src = ImageIO.read(file);
            if (src == null) {
                lastError = "Could not read the image file.";
                return null;
            }

            BufferedImage scaled = downscale(src);
            BufferedImage rgb = flatten(scaled);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            boolean wrote = ImageIO.write(rgb, "jpg", out);
            if (!wrote) {
                lastError = "Could not encode the image.";
                return null;
            }

            byte[] bytes = out.toByteArray();
            String b64 = Base64.getEncoder().encodeToString(bytes);
            return "data:image/jpeg;base64," + b64;
        } catch (IOException e) {
            lastError = "Failed to process image: " + e.getMessage();
            return null;
        }
    }

    private static String lastError;

    public static String getLastError() {
        return lastError == null ? "Could not process the image." : lastError;
    }

    private static BufferedImage downscale(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        int longest = Math.max(w, h);
        if (longest <= MAX_DIMENSION) {
            return src;
        }
        double scale = (double) MAX_DIMENSION / longest;
        int nw = Math.max(1, (int) Math.round(w * scale));
        int nh = Math.max(1, (int) Math.round(h * scale));

        BufferedImage dst = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = dst.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, nw, nh, null);
        g.dispose();
        return dst;
    }

    /** Flatten any alpha channel onto white (JPEG has no transparency). */
    private static BufferedImage flatten(BufferedImage src) {
        if (src.getType() == BufferedImage.TYPE_INT_RGB) {
            return src;
        }
        BufferedImage rgb = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.setComposite(AlphaComposite.SrcOver);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return rgb;
    }

    private static final int AVATAR_SIZE = 256;

    /**
     * Validates and encodes a chosen profile picture as a CIRCULAR avatar: the
     * image is center-cropped to a square, scaled to {@link #AVATAR_SIZE}px and
     * the corners are made transparent so it displays as a circle. Output is a
     * PNG data-URL (PNG keeps the circular transparency). Only .jpg/.jpeg/.png
     * are accepted. Returns null on failure (see {@link #getLastError()}).
     */
    public static String encodeAvatar(File file) {
        lastError = null;

        if (file == null) {
            lastError = "No file selected.";
            return null;
        }
        if (!hasAllowedExtension(file.getName())) {
            lastError = "Only .jpeg, .jpg or .png files are accepted.";
            return null;
        }
        if (file.length() > MAX_INPUT_BYTES) {
            lastError = "Image is too large (max 8 MB).";
            return null;
        }
        if (!isRealImage(file)) {
            lastError = "File is not a valid JPG or PNG image.";
            return null;
        }

        try {
            BufferedImage src = ImageIO.read(file);
            if (src == null) {
                lastError = "Could not read the image file.";
                return null;
            }

            // Center-crop to a square.
            int side = Math.min(src.getWidth(), src.getHeight());
            int x = (src.getWidth() - side) / 2;
            int y = (src.getHeight() - side) / 2;
            BufferedImage square = src.getSubimage(x, y, side, side);

            // Scale to AVATAR_SIZE.
            BufferedImage scaled = new BufferedImage(AVATAR_SIZE, AVATAR_SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = scaled.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(square, 0, 0, AVATAR_SIZE, AVATAR_SIZE, null);
            g.dispose();

            // Apply a circular mask (transparent outside the circle).
            double center = AVATAR_SIZE / 2.0;
            double radius = center;
            for (int py = 0; py < AVATAR_SIZE; py++) {
                for (int px = 0; px < AVATAR_SIZE; px++) {
                    double dx = px - center + 0.5;
                    double dy = py - center + 0.5;
                    double dist = Math.sqrt(dx * dx + dy * dy);
                    if (dist > radius) {
                        scaled.setRGB(px, py, 0x00000000); // fully transparent
                    }
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            boolean wrote = ImageIO.write(scaled, "png", out);
            if (!wrote) {
                lastError = "Could not encode the avatar.";
                return null;
            }
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            lastError = "Failed to process avatar: " + e.getMessage();
            return null;
        }
    }

    /** Decodes a data/base64 string to a JavaFX Image (null-safe). */
    public static Image imageFromData(String dataUrl) {
        if (dataUrl != null && dataUrl.startsWith("data:image")) {
            try {
                String b64 = dataUrl.substring(dataUrl.indexOf(',') + 1);
                byte[] bytes = Base64.getDecoder().decode(b64);
                return new Image(new java.io.ByteArrayInputStream(bytes));
            } catch (Exception ignore) {
            }
        }
        return null;
    }

    /**
     * Builds a CIRCULAR avatar ImageView from a data/base64 string (or null, in
     * which case the view is empty and the caller should show initials). The
     * image is center-cropped to a square and clipped to a circle.
     */
    public static ImageView circularAvatar(String dataUrl, double diameter) {
        ImageView view = new ImageView();
        Image img = imageFromData(dataUrl);
        if (img != null) {
            view.setImage(img);
            view.setFitWidth(diameter);
            view.setFitHeight(diameter);
            // Center-crop: fill the square, crop overflow.
            view.setPreserveRatio(true);
            view.setSmooth(true);
            javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(diameter / 2, diameter / 2, diameter / 2);
            view.setClip(clip);
        }
        view.setFitWidth(diameter);
        view.setFitHeight(diameter);
        return view;
    }

    /**
     * Builds a fixed-size circular avatar node: if {@code dataUrl} is a valid
     * image it is shown (center-cropped + clipped to a circle), otherwise an
     * initials label with {@code fallbackStyle} is shown. Same size either way,
     * so booking/profile layouts stay stable whether or not a photo exists.
     */
    public static javafx.scene.layout.StackPane circularAvatarOrInitials(
            String dataUrl, String initials, double diameter, String fallbackStyle) {
        javafx.scene.layout.StackPane box = new javafx.scene.layout.StackPane();
        box.setPrefSize(diameter, diameter);
        box.setMinSize(diameter, diameter);
        box.setMaxSize(diameter, diameter);

        Image img = imageFromData(dataUrl);
        if (img != null) {
            ImageView view = new ImageView(img);
            view.setFitWidth(diameter);
            view.setFitHeight(diameter);
            view.setPreserveRatio(true);
            view.setSmooth(true);
            javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(diameter / 2, diameter / 2, diameter / 2);
            view.setClip(clip);
            box.getChildren().add(view);
        } else {
            javafx.scene.control.Label init = new javafx.scene.control.Label(initials == null ? "?" : initials);
            init.setAlignment(javafx.geometry.Pos.CENTER);
            init.setPrefSize(diameter, diameter);
            if (fallbackStyle != null) {
                init.setStyle(fallbackStyle);
            }
            box.getChildren().add(init);
        }
        return box;
    }

    /** Builds an ImageView from a data/base64 string (null-safe), fitting a box. */
    public static ImageView imageViewFromData(String dataUrl, double fitWidth, double fitHeight) {
        ImageView view = new ImageView();
        if (dataUrl != null && dataUrl.startsWith("data:image")) {
            try {
                String b64 = dataUrl.substring(dataUrl.indexOf(',') + 1);
                byte[] bytes = Base64.getDecoder().decode(b64);
                Image img = new Image(new java.io.ByteArrayInputStream(bytes));
                view.setImage(img);
            } catch (Exception ignore) {
            }
        }
        view.setFitWidth(fitWidth);
        view.setFitHeight(fitHeight);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }
}
