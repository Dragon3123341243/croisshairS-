package dev.dragon.crosshair;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;

import java.awt.image.BufferedImage;

public final class CrosshairRenderer {
    private static final Identifier WINDOWS_SPINNER =
            Identifier.of("custom_crosshair", "textures/gui/windows_spinner.png");
    private static final long ANIMATION_START_NANOS = System.nanoTime();

    private static String cachedData = "";
    private static BufferedImage imported;

    private CrosshairRenderer() {}

    public static void render(DrawContext context, int screenWidth, int screenHeight) {
        CrosshairConfig.Data data = CrosshairConfig.data;
        if (!data.modEnabled || !data.customCrosshair) return;

        int centerX = screenWidth / 2 + data.offsetX;
        int centerY = screenHeight / 2 + data.offsetY;
        int size = Math.max(1, data.size);
        int color = withAlpha(data.color, data.alpha);

        if (data.uniqueCrosshair) {
            if (!data.pngBase64.isBlank()) {
                if (!data.pngBase64.equals(cachedData)) {
                    cachedData = data.pngBase64;
                    imported = ImageProcessor.decode(cachedData);
                }
                if (imported != null) {
                    drawImage(context, imported, centerX, centerY, size, color);
                } else {
                    drawWindowsSpinner(context, centerX, centerY, size, color, data);
                }
            } else if (hasCanvas(data.canvas)) {
                drawCanvas(context, data.canvas, centerX, centerY, size, color);
            } else {
                drawWindowsSpinner(context, centerX, centerY, size, color, data);
            }
            return;
        }

        switch (data.preset) {
            case "Triangle" -> triangle(context, centerX, centerY, size, data, color);
            case "Ring" -> drawWindowsSpinner(context, centerX, centerY, size, color, data);
            default -> cross(context, centerX, centerY, size, data, color);
        }
    }

    private static void drawWindowsSpinner(DrawContext context, int centerX, int centerY,
                                           int configuredSize, int color, CrosshairConfig.Data data) {
        // A one-pixel quad cannot physically represent a ring. Keep a small readable
        // footprint at the bottom of the size range; all larger sizes are exact.
        int drawSize = Math.max(7, configuredSize);
        double elapsedSeconds = (System.nanoTime() - ANIMATION_START_NANOS) / 1_000_000_000.0;
        float rotation = data.glintAnimation
                ? (float) ((elapsedSeconds * data.glintSpeed * 360.0) % 360.0)
                : 0.0f;

        var matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate(centerX, centerY);
        matrices.rotate((float) Math.toRadians(rotation));
        matrices.translate(-centerX, -centerY);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, WINDOWS_SPINNER,
                centerX - drawSize / 2, centerY - drawSize / 2,
                0.0f, 0.0f, drawSize, drawSize,
                512, 512, color);
        matrices.popMatrix();
    }

    private static int withAlpha(int color, int percent) {
        return (((color >>> 24) * percent / 100) << 24) | (color & 0x00FFFFFF);
    }

    private static void pixel(DrawContext context, int x, int y, int argb) {
        if ((argb >>> 24) > 0) context.fill(x, y, x + 1, y + 1, argb);
    }

    private static void cross(DrawContext context, int x, int y, int size,
                              CrosshairConfig.Data data, int color) {
        int scale = Math.max(1, size / 24);
        int thickness = data.thickness * scale;
        int gap = data.gap * scale;
        int length = Math.max(1, size / 2);
        rect(context, x - length - gap - thickness, y - thickness / 2, thickness, length, color, data);
        rect(context, x + gap, y - thickness / 2, thickness, length, color, data);
        rect(context, x - thickness / 2, y - length - gap, thickness, length, color, data);
        rect(context, x - thickness / 2, y + gap, thickness, length, color, data);
    }

    private static void rect(DrawContext context, int x, int y, int width, int height,
                             int color, CrosshairConfig.Data data) {
        if (data.outline && data.outlineThickness > 0) {
            context.fill(x - data.outlineThickness, y - data.outlineThickness,
                    x + width + data.outlineThickness, y + height + data.outlineThickness,
                    withAlpha(data.outlineColor, 100));
        }
        context.fill(x, y, x + width, y + height, color);
    }

    private static void triangle(DrawContext context, int x, int y, int size,
                                 CrosshairConfig.Data data, int color) {
        int radius = Math.max(2, size / 2);
        line(context, x, y - radius, x - radius, y + radius / 2, color, data);
        line(context, x - radius, y + radius / 2, x + radius, y + radius / 2, color, data);
        line(context, x + radius, y + radius / 2, x, y - radius, color, data);
    }

    private static void line(DrawContext context, int x1, int y1, int x2, int y2,
                             int color, CrosshairConfig.Data data) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / Math.max(1, steps);
            int y = y1 + (y2 - y1) * i / Math.max(1, steps);
            rect(context, x, y, Math.max(1, data.thickness), Math.max(1, data.thickness), color, data);
        }
    }

    private static boolean hasCanvas(int[][] pixels) {
        if (pixels == null) return false;
        for (int[] row : pixels) {
            if (row != null) for (int value : row) if (value != 0) return true;
        }
        return false;
    }

    private static void drawCanvas(DrawContext context, int[][] pixels, int centerX, int centerY,
                                   int size, int tint) {
        int resolution = pixels.length;
        int originX = centerX - size / 2;
        int originY = centerY - size / 2;
        for (int y = 0; y < resolution; y++) {
            for (int x = 0; x < resolution; x++) {
                if (pixels[y][x] == 0) continue;
                int source = pixels[y][x];
                int rgb = (((source >> 16 & 255) * (tint >> 16 & 255) / 255) << 16)
                        | (((source >> 8 & 255) * (tint >> 8 & 255) / 255) << 8)
                        | ((source & 255) * (tint & 255) / 255);
                int x0 = originX + x * size / resolution;
                int y0 = originY + y * size / resolution;
                int x1 = originX + (x + 1) * size / resolution;
                int y1 = originY + (y + 1) * size / resolution;
                context.fill(x0, y0, Math.max(x0 + 1, x1), Math.max(y0 + 1, y1),
                        withAlpha((source & 0xFF000000) | rgb, tint >>> 24));
            }
        }
    }

    private static void drawImage(DrawContext context, BufferedImage image, int centerX, int centerY,
                                  int size, int tint) {
        int width = image.getWidth();
        int height = image.getHeight();
        int originX = centerX - size / 2;
        int originY = centerY - size / 2;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int source = image.getRGB(x * width / size, y * height / size);
                int alpha = source >>> 24;
                if (alpha < 3) continue;
                int rgb = (((source >> 16 & 255) * (tint >> 16 & 255) / 255) << 16)
                        | (((source >> 8 & 255) * (tint >> 8 & 255) / 255) << 8)
                        | ((source & 255) * (tint & 255) / 255);
                pixel(context, originX + x, originY + y,
                        withAlpha((alpha << 24) | rgb, tint >>> 24));
            }
        }
    }
}
