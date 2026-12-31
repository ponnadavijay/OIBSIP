package com.oibsip.reservation.frontend.shared;

import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/** The train photo behind every page, darkened so text on it stays readable. */
public class PhotoPanel extends JPanel {
    private static final BufferedImage PHOTO = load();

    /** The photo at the size of this panel, so that scrolling does not scale it again. */
    private BufferedImage scaled;

    public PhotoPanel(LayoutManager layout) {
        super(layout);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (scaled == null || scaled.getWidth() != getWidth() || scaled.getHeight() != getHeight()) scaled = scale();
        graphics.drawImage(scaled, 0, 0, null);
    }

    private BufferedImage scale() {
        int w = Math.max(1, getWidth());
        int h = Math.max(1, getHeight());
        double ratio = Math.max((double) w / PHOTO.getWidth(), (double) h / PHOTO.getHeight());
        int pw = (int) Math.ceil(PHOTO.getWidth() * ratio);
        int ph = (int) Math.ceil(PHOTO.getHeight() * ratio);
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = Theme.smooth(image.getGraphics());
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(PHOTO, (w - pw) / 2, (h - ph) / 2, pw, ph, null);
        g.setPaint(new GradientPaint(0, 0, new Color(8, 18, 38, 130), 0, h, new Color(8, 18, 38, 200)));
        g.fillRect(0, 0, w, h);
        g.dispose();
        return image;
    }

    private static BufferedImage load() {
        try {
            return ImageIO.read(PhotoPanel.class.getResource("/photos/train.jpg"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
