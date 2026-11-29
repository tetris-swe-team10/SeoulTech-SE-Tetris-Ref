package seoultech.se.tetris.component;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Taskbar;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

/** Launcher icon from Figma's App Icon / E component (445:11013). */
final class GameIcon {
    private static final int SIZE = 256;
    private static final String ART_PATH = "assets/generated/app-icon-e-art.png";
    private static final int[][] T_PIECE = {{30, 186}, {60, 186}, {90, 186}, {60, 216}};
    private static final int[][] L_PIECE = {{134, 216}, {164, 216}, {194, 216}, {194, 186}};

    private GameIcon() {}

    static void install(JFrame window) {
        BufferedImage large = draw();
        window.setIconImages(List.of(large, resize(large, 128), resize(large, 64),
            resize(large, 48), resize(large, 32), resize(large, 24), resize(large, 16)));

        if (Taskbar.isTaskbarSupported()) {
            Taskbar taskbar = Taskbar.getTaskbar();
            if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) taskbar.setIconImage(large);
        }
    }

    static BufferedImage draw() {
        BufferedImage icon = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setPaint(new LinearGradientPaint(0, 0, 0, SIZE, new float[]{0, .45f, 1},
                new Color[]{new Color(0xd8743a), new Color(0x5a2616), new Color(0x120c0a)}));
            g.fillRect(0, 0, SIZE, SIZE);

            BufferedImage art = loadArt();
            if (art != null) g.drawImage(art, 11, 3, 241, 241, null);
            drawWall(g);
            for (int[] block : T_PIECE) drawBlock(g, block, 0xa45add, 0xc98af0, 0x6b2f98);
            for (int[] block : L_PIECE) drawBlock(g, block, 0x22c7e8, 0xb6f2fb, 0x127a92);

            RoundRectangle2D outer = new RoundRectangle2D.Double(0, 0, SIZE, SIZE, 104, 104);
            Area border = new Area(outer);
            border.subtract(new Area(new RoundRectangle2D.Double(6, 6, 244, 244, 92, 92)));
            g.setColor(new Color(0xe0b060));
            g.fill(border);

            BufferedImage mask = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D maskGraphics = mask.createGraphics();
            try {
                maskGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                maskGraphics.fill(outer);
            } finally {
                maskGraphics.dispose();
            }
            g.setComposite(AlphaComposite.DstIn);
            g.drawImage(mask, 0, 0, null);
        } finally {
            g.dispose();
        }
        return icon;
    }

    private static BufferedImage loadArt() {
        InputStream resource = GameIcon.class.getResourceAsStream("/" + ART_PATH);
        try (InputStream art = resource != null ? resource : Files.newInputStream(Path.of(ART_PATH))) {
            BufferedImage image = ImageIO.read(art);
            if (image != null) return image;
            throw new IOException("Unrecognized image format");
        } catch (IOException e) {
            Logger.getLogger(GameIcon.class.getName()).log(Level.WARNING, "Could not load " + ART_PATH, e);
            return null;
        }
    }

    private static void drawWall(Graphics2D g) {
        fill(g, 0x4a3a2e, 0, 150, SIZE, 106);
        for (int x = 4; x < SIZE; x += 56) fill(g, 0x5a4636, x, 128, 32, 24);
        g.setColor(new Color(0x5e4a3a));
        for (int row = 0; row < 5; row++) {
            for (int x = 2 - (row % 2) * 26; x < SIZE; x += 52) {
                g.fillRoundRect(x, 154 + 22 * row, 48, 18, 4, 4);
            }
        }
    }

    private static void drawBlock(Graphics2D g, int[] position, int base, int light, int dark) {
        Graphics2D cell = (Graphics2D) g.create(position[0], position[1], 30, 30);
        try {
            cell.clip(new RoundRectangle2D.Double(0, 0, 30, 30, 4.8, 4.8));
            fill(cell, base, 0, 0, 30, 30);
            fill(cell, light, 0, 0, 30, 4);
            fill(cell, light, 0, 0, 4, 30);
            fill(cell, dark, 0, 26, 30, 4);
            fill(cell, dark, 26, 0, 4, 30);
            cell.setComposite(AlphaComposite.SrcOver.derive(.55f));
            fill(cell, dark, 9, 11, 3, 3);
            fill(cell, dark, 18, 17, 3, 3);
            fill(cell, dark, 13, 21, 3, 3);
        } finally {
            cell.dispose();
        }
    }

    private static BufferedImage resize(BufferedImage source, int size) {
        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = scaled.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(source, 0, 0, size, size, null);
        } finally {
            g.dispose();
        }
        return scaled;
    }

    private static void fill(Graphics2D g, int color, int x, int y, int width, int height) {
        g.setColor(new Color(color));
        g.fillRect(x, y, width, height);
    }
}
