// src/com/emojipet/gui/PlaceholderArt.java
package com.emojipet.gui;

import com.emojipet.model.Mood;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Random;

// Draws simple stand-in pictures with Java 2D for any image that has not been drawn yet.
// ImageLoader only uses these when the real PNG is missing from src/images,
// so the game is fully playable before the art is finished.
public class PlaceholderArt {

    // ---------------- pets (512 x 512) ----------------
    public static BufferedImage pet(String species, Mood mood) {
        BufferedImage img = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = start(img);

        Color face;
        if (species.equals("cat")) {
            face = new Color(255, 183, 77);
        } else if (species.equals("devil")) {
            face = new Color(155, 89, 182);
        } else {
            face = new Color(255, 214, 10);
        }
        if (mood == Mood.DEAD) {
            face = new Color(175, 175, 175);
        } else if (mood == Mood.SICK) {
            face = mix(face, new Color(140, 200, 110));
        }
        Color outline = face.darker();

        //devil horns
        if (species.equals("devil")) {
            g.setColor(mood == Mood.DEAD ? Color.GRAY : new Color(192, 57, 43));
            g.fillPolygon(new int[] {130, 105, 215}, new int[] {170, 40, 115}, 3);
            g.fillPolygon(new int[] {382, 407, 297}, new int[] {170, 40, 115}, 3);
        }
        //cat ears
        if (species.equals("cat")) {
            g.setColor(face);
            g.fillPolygon(new int[] {110, 125, 230}, new int[] {210, 50, 120}, 3);
            g.fillPolygon(new int[] {402, 387, 282}, new int[] {210, 50, 120}, 3);
            g.setColor(new Color(255, 160, 170));
            g.fillPolygon(new int[] {140, 145, 205}, new int[] {175, 90, 135}, 3);
            g.fillPolygon(new int[] {372, 367, 307}, new int[] {175, 90, 135}, 3);
        }

        //face
        g.setColor(face);
        g.fillOval(76, 96, 360, 360);
        g.setStroke(new BasicStroke(8));
        g.setColor(outline);
        g.drawOval(76, 96, 360, 360);

        //cheeks
        if (mood == Mood.HAPPY) {
            g.setColor(new Color(255, 120, 120, 120));
            g.fillOval(130, 300, 60, 36);
            g.fillOval(322, 300, 60, 36);
        }

        //eyes
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (mood) {
            case HAPPY:
                g.drawArc(171, 230, 50, 40, 0, 180);
                g.drawArc(291, 230, 50, 40, 0, 180);
                break;
            case SLEEPING:
                g.drawArc(171, 215, 50, 40, 180, 180);
                g.drawArc(291, 215, 50, 40, 180, 180);
                break;
            case TIRED:
                g.fillArc(178, 222, 36, 48, 180, 180);
                g.fillArc(298, 222, 36, 48, 180, 180);
                g.drawLine(172, 246, 220, 246);
                g.drawLine(292, 246, 340, 246);
                break;
            case DEAD:
                g.drawLine(176, 222, 216, 262);
                g.drawLine(216, 222, 176, 262);
                g.drawLine(296, 222, 336, 262);
                g.drawLine(336, 222, 296, 262);
                break;
            case BORED:
                g.setColor(Color.WHITE);
                g.fillOval(172, 220, 48, 48);
                g.fillOval(292, 220, 48, 48);
                g.setColor(Color.BLACK);
                g.fillOval(186, 222, 20, 20);
                g.fillOval(306, 222, 20, 20);
                break;
            default:
                g.fillOval(178, 222, 36, 48);
                g.fillOval(298, 222, 36, 48);
                g.setColor(Color.WHITE);
                g.fillOval(190, 230, 12, 12);
                g.fillOval(310, 230, 12, 12);
                break;
        }

        //cat nose and whiskers
        if (species.equals("cat")) {
            g.setColor(new Color(240, 98, 146));
            g.fillPolygon(new int[] {240, 272, 256}, new int[] {292, 292, 310}, 3);
            g.setColor(outline);
            g.setStroke(new BasicStroke(4));
            g.drawLine(110, 300, 200, 310);
            g.drawLine(110, 335, 200, 325);
            g.drawLine(402, 300, 312, 310);
            g.drawLine(402, 335, 312, 325);
        }

        //mouth
        g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Color mouth = new Color(120, 30, 40);
        switch (mood) {
            case HAPPY:
                g.setColor(mouth);
                g.fillArc(181, 285, 150, 110, 180, 180);
                if (species.equals("devil")) {
                    g.setColor(Color.WHITE);
                    g.fillPolygon(new int[] {200, 222, 211}, new int[] {340, 340, 362}, 3);
                    g.fillPolygon(new int[] {290, 312, 301}, new int[] {340, 340, 362}, 3);
                } else {
                    g.setColor(new Color(240, 98, 120));
                    g.fillOval(226, 358, 60, 30);
                }
                break;
            case HUNGRY:
                g.setColor(mouth);
                g.fillOval(221, 320, 70, 60);
                g.setColor(new Color(100, 181, 246));
                g.fillOval(282, 370, 18, 30);
                break;
            case SLEEPING:
                g.setColor(mouth);
                g.fillOval(241, 340, 30, 24);
                g.setFont(new Font("SansSerif", Font.BOLD, 60));
                g.setColor(new Color(63, 81, 181));
                g.drawString("Z", 432, 210);
                g.setFont(new Font("SansSerif", Font.BOLD, 40));
                g.drawString("z", 470, 160);
                break;
            case TIRED:
                g.setColor(mouth);
                g.drawArc(216, 345, 80, 40, 0, 180);
                break;
            case BORED:
                g.setColor(mouth);
                g.drawLine(216, 360, 300, 348);
                break;
            case NEEDS_TOILET:
            case SICK:
                g.setColor(mouth);
                int[] xs = {206, 226, 246, 266, 286, 306};
                int[] ys = {355, 340, 355, 340, 355, 340};
                g.drawPolyline(xs, ys, xs.length);
                break;
            default:
                g.setColor(mouth);
                g.drawLine(211, 350, 301, 350);
                break;
        }

        //extras for some moods
        if (mood == Mood.NEEDS_TOILET) {
            //sweat drop
            g.setColor(new Color(100, 181, 246));
            g.fillOval(370, 170, 34, 46);
            g.fillPolygon(new int[] {372, 402, 387}, new int[] {185, 185, 150}, 3);
        } else if (mood == Mood.DIRTY) {
            //mud spots and a fly
            g.setColor(new Color(121, 85, 72, 200));
            g.fillOval(140, 330, 50, 34);
            g.fillOval(320, 160, 40, 28);
            g.fillOval(280, 390, 36, 24);
            g.setColor(Color.DARK_GRAY);
            g.fillOval(420, 120, 16, 16);
            g.setColor(new Color(200, 200, 200));
            g.fillOval(410, 106, 14, 10);
            g.fillOval(432, 106, 14, 10);
        } else if (mood == Mood.SICK) {
            //thermometer
            g.setStroke(new BasicStroke(1));
            g.setColor(Color.WHITE);
            g.fillRoundRect(300, 330, 110, 18, 18, 18);
            g.setColor(Color.RED);
            g.fillOval(398, 326, 26, 26);
            g.fillRect(330, 335, 70, 8);
        }

        g.dispose();
        return img;
    }

    // ---------------- backgrounds ----------------
    public static BufferedImage background(String name) {
        int w = 960;
        int h = 680;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = start(img);

        if (name.equals("room_day") || name.equals("room_night")) {
            boolean night = name.equals("room_night");
            //wall
            g.setPaint(night ? new GradientPaint(0, 0, new Color(40, 45, 90), 0, h, new Color(70, 70, 120))
                             : new GradientPaint(0, 0, new Color(200, 232, 255), 0, h, new Color(255, 240, 220)));
            g.fillRect(0, 0, w, h);
            //floor
            g.setColor(night ? new Color(80, 60, 70) : new Color(214, 170, 120));
            g.fillRect(0, (int) (h * 0.72), w, h);
            g.setColor(night ? new Color(60, 45, 55) : new Color(190, 145, 100));
            for (int x = 0; x < w; x += 120) {
                g.drawLine(x, (int) (h * 0.72), x - 60, h);
            }
            //window
            g.setColor(night ? new Color(20, 24, 60) : new Color(135, 206, 250));
            g.fillRect(70, 70, 220, 170);
            g.setColor(night ? new Color(245, 245, 200) : new Color(255, 213, 79));
            g.fillOval(190, 95, 60, 60);
            if (night) {
                g.setColor(new Color(20, 24, 60));
                g.fillOval(208, 88, 56, 56);
            }
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(10));
            g.drawRect(70, 70, 220, 170);
            g.drawLine(180, 70, 180, 240);
            //rug
            g.setColor(night ? new Color(120, 70, 110) : new Color(239, 154, 154));
            g.fillOval(w / 2 - 230, (int) (h * 0.80), 460, 90);
        } else if (name.equals("death_bg")) {
            g.setPaint(new GradientPaint(0, 0, new Color(30, 30, 45), 0, h, new Color(70, 60, 85)));
            g.fillRect(0, 0, w, h);
            Random r = new Random(3);
            g.setColor(new Color(255, 255, 255, 150));
            for (int i = 0; i < 70; i++) {
                int s = 2 + r.nextInt(3);
                g.fillOval(r.nextInt(w), r.nextInt(h / 2), s, s);
            }
            g.setColor(new Color(40, 60, 40));
            g.fillRect(0, h - 90, w, 90);
        } else {
            //menu_bg and anything else
            g.setPaint(new GradientPaint(0, 0, new Color(255, 236, 179), w, h, new Color(255, 204, 188)));
            g.fillRect(0, 0, w, h);
            Random r = new Random(7);
            for (int i = 0; i < 25; i++) {
                int s = 20 + r.nextInt(60);
                g.setColor(new Color(255, 255, 255, 70));
                g.fillOval(r.nextInt(w), r.nextInt(h), s, s);
            }
        }
        g.dispose();
        return img;
    }

    // ---------------- small interface pictures ----------------
    public static BufferedImage ui(String name) {
        BufferedImage img = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = start(img);

        if (name.equals("coin")) {
            g.setColor(new Color(255, 193, 7));
            g.fillOval(8, 8, 240, 240);
            g.setColor(new Color(255, 160, 0));
            g.setStroke(new BasicStroke(14));
            g.drawOval(40, 40, 176, 176);
            centerText(g, "$", new Font("SansSerif", Font.BOLD, 140), new Color(200, 120, 0), 128, 128);
        } else if (name.equals("heart")) {
            g.setColor(new Color(244, 67, 54));
            g.fillOval(20, 40, 120, 120);
            g.fillOval(116, 40, 120, 120);
            Polygon p = new Polygon();
            p.addPoint(26, 125);
            p.addPoint(230, 125);
            p.addPoint(128, 236);
            g.fillPolygon(p);
        } else if (name.equals("gravestone")) {
            g.setColor(new Color(120, 180, 90));
            g.fillOval(10, 200, 236, 50);
            g.setColor(new Color(150, 150, 160));
            g.fillRoundRect(58, 30, 140, 200, 140, 120);
            g.fillRect(58, 110, 140, 120);
            centerText(g, "RIP", new Font("SansSerif", Font.BOLD, 46), new Color(80, 80, 90), 128, 120);
        } else if (name.equals("empty_slot")) {
            g.setColor(new Color(255, 255, 255, 160));
            g.fillOval(28, 28, 200, 200);
            g.setColor(Theme.ACCENT);
            g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[] {22, 18}, 0));
            g.drawOval(28, 28, 200, 200);
            g.setStroke(new BasicStroke(18, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(128, 78, 128, 178);
            g.drawLine(78, 128, 178, 128);
        } else {
            //app_icon and anything else
            g.drawImage(pet("smiley", Mood.HAPPY), 0, 0, 256, 256, null);
        }
        g.dispose();
        return img;
    }

    // ---------------- helpers ----------------
    private static Graphics2D start(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }

    private static Color mix(Color a, Color b) {
        return new Color((a.getRed() + b.getRed()) / 2, (a.getGreen() + b.getGreen()) / 2, (a.getBlue() + b.getBlue()) / 2);
    }

    private static void centerText(Graphics2D g, String text, Font font, Color color, int cx, int cy) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics fm = g.getFontMetrics();
        int x = cx - fm.stringWidth(text) / 2;
        int y = cy + (fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(text, x, y);
    }
}
