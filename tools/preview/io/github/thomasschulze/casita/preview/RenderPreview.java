// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.MouthDrive;
import io.github.thomasschulze.casita.animation.Phase;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.ShowProgram;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Trick;
import io.github.thomasschulze.casita.animation.Weather;
import io.github.thomasschulze.casita.render.CasitaRenderer;
import io.github.thomasschulze.casita.render.CasitaStyle;
import io.github.thomasschulze.casita.render.FigureFit;
import io.github.thomasschulze.casita.render.FigureRenderer;
import io.github.thomasschulze.casita.render.ShowScene;
import io.github.thomasschulze.casita.render.SolidCasitaRenderer;
import io.github.thomasschulze.casita.render.SkinPalette;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;
import javax.imageio.ImageIO;

/**
 * Renders the skin off the kiosk: a contact sheet of every phase, an animation's frames, the skin picker thumbnail
 * and the plugin icon, and for the screensaver a still, a sheet of every act, a sheet of every weather, a sheet of the
 * sun and the moon moving, a sheet of the sky through the sun's states from night to noon and back, the frames of a
 * whole day in a few seconds, the frames of several acts, the frames of the newest act, the last {@link Trick},
 * alone, and the frames of the moonwalk by day for the README. The solid look, the kiosk's 3D look, gets a contact
 * sheet of every phase full screen and on the docked card, a sheet of every act, the frames of the moonwalk with its
 * spins and of the kickflip, and the frames of the kickflip by day for the README. Not part of the plugin package.
 *
 * <p>Usage: {@code RenderPreview <preview dir> <assets dir>}
 */
public final class RenderPreview {
    private static final CasitaRenderer RENDERER = new CasitaRenderer();
    private static final CasitaStyle STYLE = CasitaStyle.withBodyColor(CasitaStyle.DEFAULT_BODY_COLOR);
    private static final ShowScene SHOW = new ShowScene();
    private static final SolidCasitaRenderer SOLID = new SolidCasitaRenderer();
    /** The screensaver's seed for the GIF, its rests and the acts it plays, and how many acts the GIF shows. */
    private static final long SHOW_SEED = 7;
    private static final long SHOW_STEP_MS = 20;
    private static final long SHOW_REST_MS = 5000;
    private static final int GIF_ACTS = 6;
    /** How much of each rest the GIF keeps. */
    private static final long GIF_REST_MS = 600;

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
            return ms % 1700 < 220 ? 0 : (float) (syllable * phrase);
        }

        static final long END_MS = 12000;
    }

    public static void main(String[] args) throws IOException {
        File previews = new File(args[0]);
        File assets = new File(args[1]);
        new File(previews, "frames").mkdirs();
        writeFrames(new File(previews, "frames"));
        writeSheet(new File(previews, "casita-sheet.png"));
        ImageIO.write(thumbnail(), "png", new File(previews, "skin.png"));
        ImageIO.write(icon(), "png", new File(assets, "icon.png"));
        new File(previews, "screensaver-frames").mkdirs();
        writeScreensaverFrames(new File(previews, "screensaver-frames"));
        new File(previews, "new-acts-frames").mkdirs();
        Trick[] tricks = Trick.values();
        writeNewActsFrames(new File(previews, "new-acts-frames"), tricks[tricks.length - 1]);
        writeActsSheet(new File(previews, "screensaver-acts.png"));
        writeWeatherSheet(new File(previews, "screensaver-weather.png"));
        writeSkySheet(new File(previews, "screensaver-sky.png"));
        writeSunSheet(new File(previews, "screensaver-sun.png"));
        new File(previews, "sun-day-frames").mkdirs();
        writeSunDayFrames(new File(previews, "sun-day-frames"));
        ImageIO.write(screensaverStill(), "png", new File(previews, "screensaver.png"));
        new File(previews, "readme-show-frames").mkdirs();
        writeReadmeShowFrames(new File(previews, "readme-show-frames"));
        writeSheet(new File(previews, "solid-casita-sheet.png"), 200, (pose, dark) -> screen(200, 200, pose, dark, SOLID));
        writeSheet(new File(previews, "solid-docked.png"), DOCKED_CELL, (pose, dark) -> card(DOCKED_CELL, pose, dark, SOLID));
        writeActsSheet(new File(previews, "solid-screensaver-acts.png"), SOLID);
        new File(previews, "solid-spin-frames").mkdirs();
        writeSolidSpinFrames(new File(previews, "solid-spin-frames"));
        new File(previews, "readme-solid-frames").mkdirs();
        writeReadmeSolidFrames(new File(previews, "readme-solid-frames"));
    }

    /** The docked card's side in the preview, its size in dp on the kiosk. */
    private static final int DOCKED_CELL = 112;

    /** Draws one cell of a contact sheet: the house in {@code pose} on a light or a {@code dark} backdrop. */
    private interface Cell {
        BufferedImage draw(Pose pose, boolean dark);
    }

    /** Every 40 ms of the moonwalk, its spins and its legs, then of the kickflip, by day at 480 by 300, the house solid. */
    private static void writeSolidSpinFrames(File dir) throws IOException {
        int index = 0;
        for (Trick trick : new Trick[] {Trick.MOONWALK, Trick.KICKFLIP}) {
            ActStage stage = stage(trick, 3);
            stage.animator().setSun(SunPosition.TYPICAL_DAY);
            index = writeActFrames(dir, stage, 480, 300, index, SOLID);
        }
    }

    /** {@code trick} alone on a stage, stepped as the preview steps. */
    private static ActStage stage(Trick trick, long seed) {
        return new ActStage(trick, new Random(seed), SHOW_STEP_MS);
    }

    /** Every 40 ms of the act on {@code stage} and the short rest after it, at {@code width} by {@code height}; returns the next index. */
    private static int writeActFrames(File dir, ActStage stage, int width, int height, int index) throws IOException {
        return writeActFrames(dir, stage, width, height, index, RENDERER);
    }

    /** As {@link #writeActFrames(File, ActStage, int, int, int)}, the house drawn by {@code figure}. */
    private static int writeActFrames(File dir, ActStage stage, int width, int height, int index, FigureRenderer figure) throws IOException {
        List<ShowFrame> frames = new ArrayList<>(stage.act());
        frames.addAll(stage.restAfter(GIF_REST_MS));
        long ms = stage.actStartMillis();
        for (ShowFrame frame : frames) {
            if (ms % 40 == 0) ImageIO.write(show(width, height, frame, figure), "png", new File(dir, String.format("f%04d.png", index++)));
            ms += SHOW_STEP_MS;
        }
        return index;
    }

    /** 640 by 400: the house winking with hearts rising, under the stars. */
    private static BufferedImage screensaverStill() {
        return show(640, 400, stage(Trick.WINK, 5).frameInto(1500));
    }

    /** A row for every act: eight moments spread over it, on a phone-like 16:10 screen; and a last row for the night. */
    private static void writeActsSheet(File file) throws IOException { writeActsSheet(file, RENDERER); }

    /** As {@link #writeActsSheet(File)}, the house drawn by {@code figure}. */
    private static void writeActsSheet(File file, FigureRenderer figure) throws IOException {
        int width = 240, height = 150, columns = 8;
        Trick[] tricks = Trick.values();
        BufferedImage sheet = new BufferedImage(width * columns, height * (tricks.length + 1), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        for (int row = 0; row < tricks.length; row++) {
            ActStage stage = stage(tricks[row], 3);
            long length = tricks[row].durationMillis();
            for (int column = 0; column < columns; column++) {
                ShowFrame frame = stage.frameInto(length * (2 * column + 1) / (2 * columns));
                g.drawImage(show(width, height, frame, figure), column * width, row * height, null);
            }
        }
        ShowFrame[] night = nightMoments();
        for (int column = 0; column < columns; column++) {
            g.drawImage(show(width, height, night[column], figure), column * width, tricks.length * height, null);
        }
        g.dispose();
        ImageIO.write(sheet, "png", file);
    }

    /**
     * The night's rest: asleep, peeking around, waking for a yawn, yawning, dozing off again, waking for a shooting
     * star, wishing on it and asleep again.
     */
    private static ShowFrame[] nightMoments() {
        ShowAnimator animator = new ShowAnimator(new Random(SHOW_SEED));
        animator.setProgram(new ShowProgram(EnumSet.of(Trick.YAWN, Trick.SHOOTING_STAR), SHOW_REST_MS));
        animator.setNightRest(true);
        ShowFrame[] moments = new ShowFrame[8];
        Map<Trick, Long> started = new EnumMap<>(Trick.class);
        boolean slept = false, peeked = false;
        Trick previous = null;
        for (long ms = 0; ms < 30 * 60_000L && Arrays.asList(moments).contains(null); ms += SHOW_STEP_MS) {
            ShowFrame frame = animator.frameAt(ms);
            Trick now = frame.trick().orElse(null);
            if (now != null && now != previous && !started.containsKey(now)) started.put(now, ms);
            previous = now;
            Pose pose = frame.pose();
            if (!slept && ms > 8000 && now == null) { moments[0] = frame; slept = true; }
            if (slept && !peeked && now == null && pose.eyeOpenness() > 0.45f && pose.sleepiness() < 0.7f && ms > 20_000) { moments[1] = frame; peeked = true; }
            Long yawn = started.get(Trick.YAWN), star = started.get(Trick.SHOOTING_STAR);
            if (yawn != null && now == Trick.YAWN) {
                if (moments[2] == null && ms - yawn >= 400) moments[2] = frame;
                if (moments[3] == null && ms - yawn >= 2200) moments[3] = frame;
                if (moments[4] == null && ms - yawn >= Trick.YAWN.durationMillis() - 500) moments[4] = frame;
            }
            if (star != null && now == Trick.SHOOTING_STAR) {
                if (moments[5] == null && ms - star >= 1500) moments[5] = frame;
                if (moments[6] == null && ms - star >= 3400) moments[6] = frame;
            }
            if (moments[6] != null && star != null && now == null && ms - star > Trick.SHOOTING_STAR.durationMillis() + 4000) moments[7] = frame;
        }
        for (int i = 0; i < moments.length; i++) if (moments[i] == null) throw new IllegalStateException("The night misses moment " + i);
        return moments;
    }

    /**
     * Every 40 ms of the moonwalk under the day's sky at 400 by 250, for the README's GIF of the screensaver. It names
     * its act rather than taking the newest, so the README keeps its picture when an act is added.
     */
    private static void writeReadmeShowFrames(File dir) throws IOException {
        ActStage stage = stage(Trick.MOONWALK, 3);
        stage.animator().setSun(SunPosition.TYPICAL_DAY);
        writeActFrames(dir, stage, 400, 250, 0);
    }

    /**
     * Every 40 ms of the kickflip under the day's sky at 400 by 250, the house solid, for the README's GIF of the 3D
     * look. It names its act, as {@link #writeReadmeShowFrames} does.
     */
    private static void writeReadmeSolidFrames(File dir) throws IOException {
        ActStage stage = stage(Trick.KICKFLIP, 3);
        stage.animator().setSun(SunPosition.TYPICAL_DAY);
        writeActFrames(dir, stage, 400, 250, 0, SOLID);
    }

    /** Every 40 ms of {@code tricks}, one after another with a short rest between them, at 480 by 300. */
    private static void writeNewActsFrames(File dir, Trick... tricks) throws IOException {
        int index = 0;
        for (Trick trick : tricks) index = writeActFrames(dir, stage(trick, 3), 480, 300, index);
    }

    /**
     * A row for every weather, the house resting in its mood by day and at night: a calm moment and, where the weather
     * has one, the moment that shows it best (a hop of joy, a tear, a flash of lightning) or else the house in the
     * middle of a dance, first under the day's sky and then under the night's.
     */
    private static void writeWeatherSheet(File file) throws IOException {
        int width = 240, height = 150, columns = 4;
        Weather[] rows = {Weather.SUNNY, Weather.SNOW, Weather.RAIN, Weather.STORM, Weather.CLOUDY, Weather.FOG,
                Weather.PARTLY_CLOUDY, Weather.POURING, Weather.HAIL, Weather.SLEET, Weather.WINDY, Weather.CLEAR_NIGHT};
        BufferedImage sheet = new BufferedImage(width * columns, height * rows.length, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        for (int row = 0; row < rows.length; row++) {
            Weather weather = rows[row];
            ShowFrame[] moments = {restingIn(weather, Daylight.DAY, 6000, null), bestMomentOf(weather, Daylight.DAY),
                    restingIn(weather, Daylight.NIGHT, 6000, null), bestMomentOf(weather, Daylight.NIGHT)};
            for (int column = 0; column < columns; column++) {
                g.drawImage(show(width, height, moments[column]), column * width, row * height, null);
            }
        }
        g.dispose();
        ImageIO.write(sheet, "png", file);
    }

    /**
     * The sun and the moon through one of their moments, eight frames half a second apart, on a landscape and on a
     * portrait screen: rows sun and moon at 240 by 150, then sun and moon at 150 by 240.
     */
    private static void writeSkySheet(File file) throws IOException {
        int columns = 8;
        int[][] screens = {{240, 150}, {150, 240}};
        BufferedImage sheet = new BufferedImage(240 * columns, 2 * 150 + 2 * 240, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        int y = 0;
        for (int[] screen : screens) {
            for (Daylight daylight : new Daylight[] {Daylight.DAY, Daylight.NIGHT}) {
                ShowAnimator animator = new ShowAnimator(new Random(SHOW_SEED));
                animator.setProgram(new ShowProgram(EnumSet.noneOf(Trick.class), 15_000));
                animator.setDaylight(daylight);
                long ms = 0;
                while (animator.frameAt(ms).skyBodyMotion().flare() == 0) ms += SHOW_STEP_MS;
                for (int column = 0; column < columns; column++) {
                    ShowFrame frame = null;
                    for (long end = ms + 500; ms < end; ms += SHOW_STEP_MS) frame = animator.frameAt(ms);
                    g.drawImage(show(screen[0], screen[1], frame), column * 240, y, null);
                }
                y += screen[1];
            }
        }
        g.dispose();
        ImageIO.write(sheet, "png", file);
    }

    /** The sun's states the sun sheet shows, from the night through dawn, sunrise, day and noon to sunset, dusk and night. */
    private static final SunPosition[] SUN_STATES = {SunPosition.rising(-20), SunPosition.rising(-9), SunPosition.rising(-4),
            SunPosition.rising(0), SunPosition.rising(6), SunPosition.rising(20), SunPosition.setting(55), SunPosition.setting(1),
            SunPosition.setting(-4), SunPosition.setting(-14)};

    /**
     * A column for each of {@link #SUN_STATES}, the house resting: rows a clear landscape screen at 240 by 150, a clear
     * portrait one at 150 by 240 (left part of each 240 px column), and a partly cloudy landscape one.
     */
    private static void writeSunSheet(File file) throws IOException {
        int[][] rows = {{240, 150}, {150, 240}, {240, 150}};
        Weather[] weathers = {Weather.UNKNOWN, Weather.UNKNOWN, Weather.PARTLY_CLOUDY};
        BufferedImage sheet = new BufferedImage(240 * SUN_STATES.length, 150 + 240 + 150, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        int y = 0;
        for (int row = 0; row < rows.length; row++) {
            for (int column = 0; column < SUN_STATES.length; column++) {
                ShowAnimator animator = new ShowAnimator(new Random(SHOW_SEED));
                animator.setProgram(new ShowProgram(EnumSet.noneOf(Trick.class), 15_000));
                animator.setWeather(weathers[row]);
                animator.setSun(SUN_STATES[column]);
                ShowFrame frame = null;
                for (long ms = 0; ms <= 6000; ms += SHOW_STEP_MS) frame = animator.frameAt(ms);
                g.drawImage(show(rows[row][0], rows[row][1], frame), column * 240, y, null);
            }
            y += rows[row][1];
        }
        g.dispose();
        ImageIO.write(sheet, "png", file);
    }

    /** How long the GIF of a whole day lasts, and the sun's highest and lowest elevation in it, in degrees. */
    private static final long SUN_DAY_MS = 10_000;
    private static final double SUN_DAY_NOON = 55, SUN_DAY_MIDNIGHT = -25;

    /**
     * A whole day in {@link #SUN_DAY_MS}, every 40 ms, from midnight through sunrise, noon and sunset back to midnight:
     * the house resting while the sun climbs and sinks as the sine of its elevation follows the time of day.
     */
    private static void writeSunDayFrames(File dir) throws IOException {
        ShowAnimator animator = new ShowAnimator(new Random(SHOW_SEED));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Trick.class), 15_000));
        double high = Math.sin(Math.toRadians(SUN_DAY_NOON)), low = Math.sin(Math.toRadians(SUN_DAY_MIDNIGHT));
        int index = 0;
        for (long ms = 0; ms < SUN_DAY_MS; ms += 40) {
            double hourAngle = 2 * Math.PI * ms / SUN_DAY_MS - Math.PI;
            float elevation = (float) Math.toDegrees(Math.asin((high + low) / 2 + (high - low) / 2 * Math.cos(hourAngle)));
            ShowFrame rest = animator.frameAt(ms);
            ShowFrame frame = new ShowFrame.Builder().pose(rest.pose()).sway(rest.sway()).seconds(rest.seconds()).skyBodyMotion(rest.skyBodyMotion())
                    .sun(SunPosition.of(elevation, hourAngle < 0)).build();
            ImageIO.write(show(320, 200, frame), "png", new File(dir, String.format("f%04d.png", index++)));
        }
    }

    /** What to wait for to show a weather at its best, or null for none. */
    private static Predicate<ShowFrame> momentOf(Weather weather) {
        switch (weather) {
            case SUNNY: case SNOW: return frame -> frame.pose().offsetY() < -0.1f;
            case RAIN: case POURING: case SLEET: case HAIL: return frame -> frame.pose().tear().visibility() > 0.9f && frame.pose().tear().cycle() > 0.45f;
            case STORM: return frame -> frame.lightningFlash() > 0.9f;
            default: return null;
        }
    }

    /** The moment that shows {@code weather} best under the sky of {@code daylight}, or a dance where it has none. */
    private static ShowFrame bestMomentOf(Weather weather, Daylight daylight) {
        Predicate<ShowFrame> moment = momentOf(weather);
        return moment == null ? dancingIn(weather, daylight) : restingIn(weather, daylight, 6000, moment);
    }

    /** The house resting in {@code weather} from {@code fromMs} on, at the first frame {@code moment} likes, if any. */
    private static ShowFrame restingIn(Weather weather, Daylight daylight, long fromMs, Predicate<ShowFrame> moment) {
        ShowAnimator animator = new ShowAnimator(new Random(SHOW_SEED));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Trick.class), 15_000));
        animator.setWeather(weather);
        animator.setDaylight(daylight);
        ShowFrame frame = null;
        for (long ms = 0; ms <= fromMs; ms += SHOW_STEP_MS) frame = animator.frameAt(ms);
        if (moment == null) return frame;
        for (long ms = fromMs; ms < fromMs + 60_000; ms += SHOW_STEP_MS) {
            frame = animator.frameAt(ms);
            if (moment.test(frame)) return frame;
        }
        throw new IllegalStateException("No such moment in " + weather);
    }

    /** The house dancing in {@code weather}: the acts go on whatever the weather. */
    private static ShowFrame dancingIn(Weather weather, Daylight daylight) {
        ActStage stage = stage(Trick.DANCE, 3);
        stage.animator().setWeather(weather);
        stage.animator().setDaylight(daylight);
        return stage.frameInto(2600);
    }

    /** Every 40 ms of several acts in a row, the rests between them cut to a moment, at the kiosk's own pace. */
    private static void writeScreensaverFrames(File dir) throws IOException {
        ShowAnimator animator = new ShowAnimator(new Random(SHOW_SEED));
        animator.setProgram(new ShowProgram(EnumSet.allOf(Trick.class), SHOW_REST_MS));
        int index = 0, acts = 0;
        long restingSince = 0;
        boolean playing = false;
        for (long ms = 0; acts < GIF_ACTS || playing; ms += SHOW_STEP_MS) {
            ShowFrame frame = animator.frameAt(ms);
            boolean now = frame.trick().isPresent();
            if (now && !playing) acts++;
            if (!now && playing) restingSince = ms;
            playing = now;
            boolean shortRest = !now && ms - restingSince < GIF_REST_MS && acts > 0;
            if ((now || shortRest) && ms % 40 == 0) {
                ImageIO.write(show(320, 200, frame), "png", new File(dir, String.format("f%04d.png", index++)));
            }
        }
    }

    private static BufferedImage show(int width, int height, ShowFrame frame) { return show(width, height, frame, RENDERER); }

    private static BufferedImage show(int width, int height, ShowFrame frame, FigureRenderer figure) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        SHOW.draw(new Java2DPainter(g), frame, STYLE, figure, width, height);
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
        writeSheet(file, 200, (pose, dark) -> screen(200, 200, pose, dark));
    }

    /** As {@link #writeSheet(File)}, with {@code cell} pixel cells drawn by {@code drawCell}. */
    private static void writeSheet(File file, int cell, Cell drawCell) throws IOException {
        Phase[] phases = {Phase.IDLE, Phase.LISTENING, Phase.THINKING, Phase.SPEAKING, Phase.SLEEPING};
        int columns = 8;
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
                    g.drawImage(drawCell.draw(pose, row % 2 == 1), column * cell, row * cell, null);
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
        return screen(width, height, pose, dark, RENDERER);
    }

    /** As {@link #screen(int, int, Pose, boolean)}, the figure drawn by {@code figure}. */
    private static BufferedImage screen(int width, int height, Pose pose, boolean dark, FigureRenderer figure) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        if (dark) {
            g.setColor(new Color(SkinPalette.DARK_BACKDROP, true));
        } else {
            g.setPaint(new GradientPaint(0, 0, new Color(SkinPalette.LIGHT_BACKDROP_TOP, true), 0, height, new Color(SkinPalette.LIGHT_BACKDROP_BOTTOM, true)));
        }
        g.fillRect(0, 0, width, height);
        figure.draw(new Java2DPainter(g), pose, STYLE, FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING));
        g.dispose();
        return image;
    }

    /** The docked card, {@code side} pixels square: the card, its edge and the figure with the card's padding, as the kiosk draws it. */
    private static BufferedImage card(int side, Pose pose, boolean dark, FigureRenderer figure) {
        BufferedImage image = new BufferedImage(side, side, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        // The kiosk rounds its 112 dp card by 28 dp.
        float radius = side * 28f / 112;
        g.setColor(new Color(dark ? SkinPalette.DARK_CARD : SkinPalette.LIGHT_CARD, true));
        g.fill(new java.awt.geom.RoundRectangle2D.Float(0.5f, 0.5f, side - 1, side - 1, 2 * radius, 2 * radius));
        g.setColor(new Color(dark ? SkinPalette.DARK_CARD_EDGE : SkinPalette.LIGHT_CARD_EDGE, true));
        g.draw(new java.awt.geom.RoundRectangle2D.Float(0.5f, 0.5f, side - 1, side - 1, 2 * radius, 2 * radius));
        figure.draw(new Java2DPainter(g), pose, STYLE, FigureFit.within(0, 0, side, side, FigureFit.DOCKED_PADDING));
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
