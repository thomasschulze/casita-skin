// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.haeuschen.preview;

import io.github.thomasschulze.haeuschen.animation.CasitaAnimator;
import io.github.thomasschulze.haeuschen.animation.MouthDrive;
import io.github.thomasschulze.haeuschen.animation.NapAnimator;
import io.github.thomasschulze.haeuschen.animation.NapFrame;
import io.github.thomasschulze.haeuschen.animation.Phase;
import io.github.thomasschulze.haeuschen.animation.Pose;
import io.github.thomasschulze.haeuschen.render.CasitaRenderer;
import io.github.thomasschulze.haeuschen.render.CasitaStyle;
import io.github.thomasschulze.haeuschen.render.FigureFit;
import io.github.thomasschulze.haeuschen.render.NightScene;
import io.github.thomasschulze.haeuschen.render.SkinPalette;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Renders the skin off the kiosk: a contact sheet of every phase, an animation's frames, the skin picker thumbnail
 * and the plugin icon, and for the screensaver a still and the frames of a doze. Not part of the plugin package.
 *
 * <p>Usage: {@code RenderPreview <preview dir> <assets dir>}
 */
public final class RenderPreview {
    private static final CasitaRenderer RENDERER = new CasitaRenderer();
    private static final CasitaStyle STYLE = CasitaStyle.withBodyColor(CasitaStyle.DEFAULT_BODY_COLOR);
    private static final NightScene NIGHT = new NightScene();
    /** The screensaver's seed: its first doze comes after about a minute. */
    private static final long NAP_SEED = 7;
    private static final long NAP_STEP_MS = 20;

    /** One scripted voice turn: wake, listen, think, speak, linger, then Voice Satellite off. */
    private static final class Script {
        static Phase phaseAt(long ms) {
            if (ms < 2500) return Phase.LISTENING;
            if (ms < 4500) return Phase.THINKING;
            if (ms < 8000) return Phase.SPEAKING;
            if (ms < 9500) return Phase.IDLE;
            return Phase.SLEEPING;
        }

        static float levelAt(long ms) {
            Phase phase = phaseAt(ms);
            if (phase == Phase.LISTENING) return ms < 600 ? 0 : (float) Math.abs(Math.sin(ms / 140.0) * Math.sin(ms / 900.0));
            if (phase != Phase.SPEAKING) return 0;
            double syllable = Math.abs(Math.sin(ms / 95.0));
            double phrase = 0.55 + 0.45 * Math.sin(ms / 700.0);
            return (float) Math.max(0, syllable * phrase - (ms % 1700 < 220 ? 1 : 0));
        }

        static final long END_MS = 12000;
    }

    public static void main(String[] args) throws IOException {
        File previews = new File(args[0]);
        File assets = new File(args[1]);
        new File(previews, "frames").mkdirs();
        writeFrames(new File(previews, "frames"));
        writeSheet(new File(previews, "haeuschen-sheet.png"));
        ImageIO.write(thumbnail(), "png", new File(previews, "voice-skin.png"));
        ImageIO.write(icon(), "png", new File(assets, "icon.png"));
        new File(previews, "screensaver-frames").mkdirs();
        writeScreensaverFrames(new File(previews, "screensaver-frames"));
        ImageIO.write(screensaverStill(), "png", new File(previews, "screensaver.png"));
    }

    /** 640 by 400: the house asleep under the stars, z's rising. */
    private static BufferedImage screensaverStill() {
        NapAnimator animator = new NapAnimator(new Random(NAP_SEED));
        NapFrame frame = null;
        for (long ms = 0; ms <= 21_000; ms += NAP_STEP_MS) frame = animator.frameAt(ms);
        return night(640, 400, frame);
    }

    /** Every 40 ms from a little before the first doze until it has fallen asleep again, at the kiosk's own pace. */
    private static void writeScreensaverFrames(File dir) throws IOException {
        long dozeAt = firstDoze();
        NapAnimator animator = new NapAnimator(new Random(NAP_SEED));
        int index = 0;
        for (long ms = 0; ms <= dozeAt + 11_000; ms += NAP_STEP_MS) {
            NapFrame frame = animator.frameAt(ms);
            if (ms < dozeAt - 3000 || ms % 40 != 0) continue;
            ImageIO.write(night(360, 240, frame), "png", new File(dir, String.format("f%04d.png", index++)));
        }
    }

    /** When the eyes first open, found by running the screensaver's animation with the same seed. */
    private static long firstDoze() {
        NapAnimator animator = new NapAnimator(new Random(NAP_SEED));
        for (long ms = 0; ms < 600_000; ms += NAP_STEP_MS) {
            if (animator.frameAt(ms).pose().eyeOpenness() > 0.3f) return ms;
        }
        throw new IllegalStateException("The house never dozed");
    }

    private static BufferedImage night(int width, int height, NapFrame frame) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        NIGHT.draw(new Java2DPainter(g), width, height, frame, STYLE);
        g.dispose();
        return image;
    }

    /** Every 40 ms of the scripted turn, full screen on the light backdrop. */
    private static void writeFrames(File dir) throws IOException {
        CasitaAnimator animator = new CasitaAnimator(new Random(7));
        int index = 0;
        for (long ms = 0; ms < Script.END_MS; ms += 20) {
            Pose pose = animator.poseAt(ms, Script.phaseAt(ms), Script.levelAt(ms), MouthDrive.VOICE_LEVEL);
            if (ms % 40 != 0) continue;
            BufferedImage frame = screen(360, 240, pose, false);
            ImageIO.write(frame, "png", new File(dir, String.format("f%04d.png", index++)));
        }
    }

    /** Rows: the phases, on light and dark backdrops in turn. Columns: moments 150 ms apart. */
    private static void writeSheet(File file) throws IOException {
        Phase[] phases = {Phase.IDLE, Phase.LISTENING, Phase.THINKING, Phase.SPEAKING, Phase.SLEEPING};
        int cell = 200, columns = 8;
        BufferedImage sheet = new BufferedImage(cell * columns, cell * phases.length, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        for (int row = 0; row < phases.length; row++) {
            CasitaAnimator animator = new CasitaAnimator(new Random(3));
            long ms = 0;
            int column = 0;
            while (column < columns) {
                float level = phases[row] == Phase.SPEAKING || phases[row] == Phase.LISTENING ? (float) Math.abs(Math.sin(ms / 120.0)) : 0;
                Pose pose = animator.poseAt(ms, phases[row], level, MouthDrive.VOICE_LEVEL);
                if (ms >= 60 && ms % 150 == 0) {
                    g.drawImage(screen(cell, cell, pose, row % 2 == 1), column * cell, row * cell, null);
                    column++;
                }
                ms += 10;
            }
        }
        g.dispose();
        ImageIO.write(sheet, "png", file);
    }

    /** 640 by 400, the full screen look while it answers. */
    private static BufferedImage thumbnail() {
        CasitaAnimator animator = new CasitaAnimator(new Random(11));
        Pose pose = Pose.NEUTRAL;
        for (long ms = 0; ms <= 900; ms += 16) pose = animator.poseAt(ms, Phase.SPEAKING, 0.75f, MouthDrive.VOICE_LEVEL);
        return screen(640, 400, pose.withoutBodyMotion(), false);
    }

    /** 256 by 256, the smiling house on a transparent background. */
    private static BufferedImage icon() {
        BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        RENDERER.draw(new Java2DPainter(g), Pose.NEUTRAL, STYLE, 128, 128, 210);
        g.dispose();
        return image;
    }

    /** The full screen look: the backdrop and the figure with Voice Only's padding, as the kiosk draws it. */
    private static BufferedImage screen(int width, int height, Pose pose, boolean dark) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        if (dark) {
            g.setColor(new Color(SkinPalette.DARK_BACKDROP, true));
        } else {
            g.setPaint(new GradientPaint(0, 0, new Color(SkinPalette.LIGHT_BACKDROP_TOP, true), 0, height, new Color(SkinPalette.LIGHT_BACKDROP_BOTTOM, true)));
        }
        g.fillRect(0, 0, width, height);
        RENDERER.draw(new Java2DPainter(g), pose, STYLE, FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING));
        g.dispose();
        return image;
    }

    private static Graphics2D graphics(BufferedImage image) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g;
    }
}
