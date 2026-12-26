// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.preview;

import io.github.thomasschulze.casita.animation.ActStage;
import io.github.thomasschulze.casita.animation.CasitaAnimator;
import io.github.thomasschulze.casita.animation.Daylight;
import io.github.thomasschulze.casita.animation.MoonPhase;
import io.github.thomasschulze.casita.animation.MouthDrive;
import io.github.thomasschulze.casita.animation.Phase;
import io.github.thomasschulze.casita.animation.Pose;
import io.github.thomasschulze.casita.animation.ShowAnimator;
import io.github.thomasschulze.casita.animation.ShowFrame;
import io.github.thomasschulze.casita.animation.ShowProgram;
import io.github.thomasschulze.casita.animation.SunPosition;
import io.github.thomasschulze.casita.animation.Act;
import io.github.thomasschulze.casita.animation.TimeOfYear;
import io.github.thomasschulze.casita.animation.Weather;
import io.github.thomasschulze.casita.render.CasitaRenderer;
import io.github.thomasschulze.casita.render.CasitaStyle;
import io.github.thomasschulze.casita.render.FigureFit;
import io.github.thomasschulze.casita.render.ShowScene;
import io.github.thomasschulze.casita.render.SkinPalette;
import io.github.thomasschulze.casita.render.VoiceHouse;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.DateTimeException;
import java.time.MonthDay;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.imageio.ImageIO;

/**
 * Renders the skin off the kiosk: contact sheets, stills, the frames of the animations, the skin picker thumbnail and the
 * plugin icon. What each picture in the preview folder shows stands in {@code .claude/skills/preview/SHEETS.md}; change it
 * there with the code. Only the sheet of the seasons has a date, each column its own; the others are in no season, so they
 * are the same whenever they are drawn. Not part of the plugin package.
 *
 * <p>Usage: {@code RenderPreview <preview dir> <assets dir>}, or for the frames of a single act alone
 * {@code RenderPreview --act <name> <frames dir> [--weather <name>] [--night | --sun <degrees>] [--date <mm-dd>]
 * [--size <w>x<h>] [--no-soft-light] [--at <ms>...]}: by day, in the {@link ActStage}'s own weather and in no season unless
 * asked otherwise (see {@link #stageFor}), at 1280 by 800, and with {@code --at}, which comes last, only the frames shown at
 * those times.
 */
public final class RenderPreview {
    private static final CasitaRenderer RENDERER = new CasitaRenderer();
    /** The house as users see it by default: its own blue, with the soft light on. */
    private static final CasitaStyle STYLE = CasitaStyle.of(CasitaStyle.DEFAULT_BODY_COLOR).withSoftLight(true);
    /** The flat house, the original look and that with the setting Soft light off, for the plugin icon and {@code --no-soft-light}. */
    private static final CasitaStyle FLAT_STYLE = STYLE.withSoftLight(false);
    private static final VoiceHouse VOICE = new VoiceHouse();
    private static final ShowScene SHOW = new ShowScene();
    /** The screensaver's seed for the animation, its pauses and the acts it plays, and how many acts the animation shows. */
    private static final long SHOW_SEED = 7;
    private static final long SHOW_STEP_MS = 20;
    private static final long SHOW_PAUSE_MS = 5000;
    private static final int ANIMATION_ACTS = 6;
    /** The time between two frames of an animation. */
    private static final long ANIMATION_STEP_MS = 40;
    /** How much of each pause the animation keeps. */
    private static final long ANIMATION_PAUSE_MS = 600;

    public static void main(String[] args) throws IOException {
        if (args[0].equals("--act")) {
            writeSingleAct(args[1], new File(args[2]), Arrays.asList(args).subList(3, args.length));
            return;
        }
        File previews = new File(args[0]);
        File assets = new File(args[1]);
        new File(previews, "frames").mkdirs();
        writeFrames(new File(previews, "frames"));
        writeSheet(new File(previews, "casita-sheet.png"));
        writeVoiceLightSheet(new File(previews, "voice-light.png"));
        ImageIO.write(thumbnail(), "png", new File(previews, "skin.png"));
        ImageIO.write(icon(), "png", new File(assets, "icon.png"));
        new File(previews, "screensaver-frames").mkdirs();
        writeScreensaverFrames(new File(previews, "screensaver-frames"));
        Act[] acts = Act.values();
        writeActFrames(new File(previews, "new-acts-frames"), stage(acts[acts.length - 1], 3), 480, 300);
        writeActsSheet(new File(previews, "screensaver-acts.png"));
        writeWeatherSheet(new File(previews, "screensaver-weather.png"));
        writeWeatherHoursSheet(new File(previews, "screensaver-weather-hours.png"));
        writeSkySheet(new File(previews, "screensaver-sky.png"));
        writeMoonSheet(new File(previews, "screensaver-moon.png"));
        writeSunSheet(new File(previews, "screensaver-sun.png"));
        writeSeasonsSheet(new File(previews, "screensaver-seasons.png"));
        new File(previews, "sun-day-frames").mkdirs();
        writeSunDayFrames(new File(previews, "sun-day-frames"));
        ImageIO.write(screensaverStill(), "png", new File(previews, "screensaver.png"));
        writeReadmeActFrames(new File(previews, "readme-acts"));
    }

    /** The exit code for an act that does not play in the weather or under the sun asked for, which the preview skill's {@code compare.py} reads. */
    private static final int DOES_NOT_PLAY = 2;

    /**
     * The frames of the act called {@code name} into {@code dir}, as {@code options}, the arguments after these two, ask for
     * it. What cannot be drawn ends the program before {@code dir} is made.
     */
    private static void writeSingleAct(String name, File dir, List<String> options) throws IOException {
        Act act = orExit(() -> actNamed(name));
        Weather weather = valueOf("--weather", options, RenderPreview::weatherNamed, null);
        SunPosition sun = valueOf("--sun", options, RenderPreview::sunAt, options.contains("--night") ? SunPosition.TYPICAL_NIGHT : null);
        TimeOfYear year = valueOf("--date", options, RenderPreview::timeOfYearOn, TimeOfYear.NONE);
        Dimension size = valueOf("--size", options, RenderPreview::sizeNamed, new Dimension(1280, 800));
        CasitaStyle style = options.contains("--no-soft-light") ? FLAT_STYLE : STYLE;
        List<Long> times = !options.contains("--at") ? null
                : orExit(() -> options.subList(options.indexOf("--at") + 1, options.size()).stream().map(RenderPreview::timeNamed).collect(Collectors.toList()));
        if (weather != null && !act.suits(weather)) {
            System.err.println(notPlayingIn(act, weather));
            System.exit(DOES_NOT_PLAY);
        }
        if (sun != null && !playsUnder(act, sun)) {
            System.err.println(notPlayingUnder(act, sun));
            System.exit(DOES_NOT_PLAY);
        }
        List<ShowFrame> frames = animationFrames(stageFor(act, weather, sun, year));
        if (times == null) {
            writeActFrames(dir, frames, style, size.width, size.height);
            return;
        }
        writeActFramesAt(orExit(() -> frameIndices(times, frames.size(), act)), dir, frames, style, size.width, size.height);
    }

    /** What {@code reader} makes of the argument after {@code option}, or {@code otherwise} if {@code options} lack it. */
    private static <T> T valueOf(String option, List<String> options, Function<String, T> reader, T otherwise) {
        return options.contains(option) ? orExit(() -> reader.apply(options.get(options.indexOf(option) + 1))) : otherwise;
    }

    /** What {@code argument} gives, or the end of the program with the reason why it is refused. */
    private static <T> T orExit(Supplier<T> argument) {
        try {
            return argument.get();
        } catch (IllegalArgumentException error) {
            System.err.println(error.getMessage());
            System.exit(1);
            throw error;
        }
    }

    /** What to say of {@code act}, which does not play in {@code weather}: where it does. */
    static String notPlayingIn(Act act, Weather weather) {
        return act + " does not play in " + weather + ". It plays in " + namesOf(Arrays.stream(Weather.values()).filter(act::suits)) + ".";
    }

    /** Whether {@code act} plays under {@code sun}: an act that needs the night sky only once that is out. */
    static boolean playsUnder(Act act, SunPosition sun) {
        return !act.needsNightSky() || sun.hasNightSky();
    }

    /** What to say of {@code act}, which does not play under {@code sun}: from where on it does. */
    static String notPlayingUnder(Act act, SunPosition sun) {
        return act + " does not play with the sun at " + sun.elevation() + " degrees. It needs the night sky, from -6 degrees down.";
    }

    /** The time {@code ms} says; one too large for a {@code long} is refused like any other without a frame. */
    private static long timeNamed(String ms) {
        try {
            return Long.parseLong(ms);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("There is no frame at " + ms + " ms.");
        }
    }

    /** Which of the {@code count} {@link #animationFrames} of {@code act} are shown at {@code times}, in ms from the first. */
    static SortedSet<Integer> frameIndices(List<Long> times, int count, Act act) {
        SortedSet<Integer> indices = new TreeSet<>();
        for (long time : times) {
            if (time < 0 || time >= count * ANIMATION_STEP_MS) {
                throw new IllegalArgumentException("There is no frame at " + time + " ms: " + act + " with its pause is " + count * ANIMATION_STEP_MS + " ms long.");
            }
            indices.add((int) (time / ANIMATION_STEP_MS));
        }
        return indices;
    }

    /** The act whose constant is {@code name}, in any case. */
    static Act actNamed(String name) {
        return constantNamed(name, "act", Act.values());
    }

    /** The weather whose constant is {@code name}, in any case. */
    static Weather weatherNamed(String name) {
        return constantNamed(name, "weather", Weather.values());
    }

    /** The setting sun {@code degrees} above the horizon, or below it if negative. */
    static SunPosition sunAt(String degrees) {
        try {
            return SunPosition.setting(Float.parseFloat(degrees));
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("There is no sun at " + degrees + " degrees. It stands from -90 to 90.");
        }
    }

    /** The time of year in the north as the day {@code date}, a month and a day such as 10-27, starts; 02-29 is 02-28. */
    static TimeOfYear timeOfYearOn(String date) {
        try {
            // 2001 is a common year, as TimeOfYear counts.
            return TimeOfYear.at(MonthDay.parse(date, DateTimeFormatter.ofPattern("MM-dd")).atYear(2001).getDayOfYear() - 1);
        } catch (DateTimeException error) {
            throw new IllegalArgumentException("There is no date " + date + ". A date is MM-DD, from 01-01 to 12-31.");
        }
    }

    /** The screen {@code size} names, its width and height in pixels, such as 1080x1920. */
    static Dimension sizeNamed(String size) {
        if (!size.matches("[1-9]\\d{2,3}x[1-9]\\d{2,3}")) {
            throw new IllegalArgumentException("There is no size " + size + ". A size is WxH in pixels, each from 100 to 9999, such as 1080x1920.");
        }
        String[] sides = size.split("x");
        return new Dimension(Integer.parseInt(sides[0]), Integer.parseInt(sides[1]));
    }

    /** The one of {@code constants}, each of them a {@code kind}, that is called {@code name}, in any case. */
    private static <E extends Enum<E>> E constantNamed(String name, String kind, E[] constants) {
        for (E constant : constants) if (constant.name().equalsIgnoreCase(name)) return constant;
        throw new IllegalArgumentException("There is no " + kind + " " + name + ". The " + kind + "s are " + namesOf(Arrays.stream(constants)) + ".");
    }

    private static String namesOf(Stream<? extends Enum<?>> constants) {
        return constants.map(Enum::name).collect(Collectors.joining(", "));
    }

    /**
     * {@code act} alone on a stage at the time of year {@code year}, in {@code weather} or, if that is null, in the stage's
     * own, and under {@code sun} or, if that is null, by day, but at night if the act needs the night sky or the weather
     * itself tells the night.
     */
    static ActStage stageFor(Act act, Weather weather, SunPosition sun, TimeOfYear year) {
        ActStage stage = stage(act, 3);
        if (weather != null) stage.animator().setWeather(weather);
        Daylight told = weather == null ? Daylight.DAY : weather.daylight().orElse(Daylight.DAY);
        stage.animator().setSun(sun != null ? sun : SunPosition.typical(act.needsNightSky() ? Daylight.NIGHT : told));
        stage.animator().setTimeOfYear(year);
        return stage;
    }

    /** {@code act} alone on a stage, stepped as the preview steps. */
    private static ActStage stage(Act act, long seed) {
        return new ActStage(act, new Random(seed), SHOW_STEP_MS);
    }

    /** Every 40 ms of the act on {@code stage} and the short pause after it. */
    static List<ShowFrame> animationFrames(ActStage stage) {
        List<ShowFrame> frames = new ArrayList<>(stage.actFrames());
        frames.addAll(stage.pauseAfter(ANIMATION_PAUSE_MS));
        return onAnimationBeat(frames, stage.actStartMillis());
    }

    /** The {@link #animationFrames} of {@code stage} at {@code width} by {@code height}. */
    private static void writeActFrames(File dir, ActStage stage, int width, int height) throws IOException {
        writeActFrames(dir, animationFrames(stage), STYLE, width, height);
    }

    private static void writeActFrames(File dir, List<ShowFrame> frames, CasitaStyle style, int width, int height) throws IOException {
        dir.mkdirs();
        int index = 0;
        for (ShowFrame frame : frames) {
            ImageIO.write(show(width, height, frame, style), "png", new File(dir, String.format("f%04d.png", index++)));
        }
    }

    /**
     * Those of {@code frames} whose index is {@code wanted}, each as {@link #writeActFrames} writes it. The frames before
     * them are drawn too, since a drop that falls from a sprite keeps the place where it let go: alone, a wet frame can
     * look different.
     */
    private static void writeActFramesAt(SortedSet<Integer> wanted, File dir, List<ShowFrame> frames, CasitaStyle style, int width, int height) throws IOException {
        dir.mkdirs();
        for (int index = 0; index <= wanted.last(); index++) {
            BufferedImage image = show(width, height, frames.get(index), style);
            if (wanted.contains(index)) ImageIO.write(image, "png", new File(dir, String.format("f%04d.png", index)));
        }
    }

    /** Whether the frame at {@code ms} on the show's clock goes into an animation. */
    private static boolean onAnimationBeat(long ms) {
        return ms % ANIMATION_STEP_MS == 0;
    }

    /** Those of {@code frames}, one step apart from {@code startMs} on the show's clock, that go into an animation. */
    private static List<ShowFrame> onAnimationBeat(List<ShowFrame> frames, long startMs) {
        List<ShowFrame> kept = new ArrayList<>();
        for (int i = 0; i < frames.size(); i++) if (onAnimationBeat(startMs + i * SHOW_STEP_MS)) kept.add(frames.get(i));
        return kept;
    }

    /** A frame lit by a flash of lightning. */
    private static final Predicate<ShowFrame> LIGHTNING = frame -> frame.lightningFlash() > 0.9f;

    /** 640 by 400: the house winking with hearts rising, under the stars. */
    private static BufferedImage screensaverStill() {
        return show(640, 400, stage(Act.WINK, 5).frameInto(1500));
    }

    /** A row for every act: eight moments spread over it, on a phone-like 16:10 screen; and a last row for the night. */
    private static void writeActsSheet(File file) throws IOException {
        int width = 240, height = 150, columns = 8;
        Act[] acts = Act.values();
        BufferedImage sheet = new BufferedImage(width * columns, height * (acts.length + 1), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        for (int row = 0; row < acts.length; row++) {
            ActStage stage = stage(acts[row], 3);
            long length = acts[row].durationMillis();
            for (int column = 0; column < columns; column++) {
                ShowFrame frame = stage.frameInto(length * (2 * column + 1) / (2 * columns));
                g.drawImage(show(width, height, frame), column * width, row * height, null);
            }
        }
        ShowFrame[] night = nightMoments();
        for (int column = 0; column < columns; column++) {
            g.drawImage(show(width, height, night[column]), column * width, acts.length * height, null);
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
        animator.setProgram(new ShowProgram(EnumSet.of(Act.YAWN, Act.SHOOTING_STAR), SHOW_PAUSE_MS));
        animator.setNightRest(true);
        ShowFrame[] moments = new ShowFrame[8];
        Map<Act, Long> started = new EnumMap<>(Act.class);
        boolean slept = false, peeked = false;
        Act previous = null;
        for (long ms = 0; ms < 30 * 60_000L && Arrays.asList(moments).contains(null); ms += SHOW_STEP_MS) {
            ShowFrame frame = animator.frameAt(ms);
            Act now = frame.act().orElse(null);
            if (now != null && now != previous && !started.containsKey(now)) started.put(now, ms);
            previous = now;
            Pose pose = frame.pose();
            if (!slept && ms > 8000 && now == null) { moments[0] = frame; slept = true; }
            if (slept && !peeked && now == null && pose.eyeOpenness() > 0.45f && pose.sleepiness() < 0.7f && ms > 20_000) { moments[1] = frame; peeked = true; }
            Long yawn = started.get(Act.YAWN), star = started.get(Act.SHOOTING_STAR);
            if (yawn != null && now == Act.YAWN) {
                if (moments[2] == null && ms - yawn >= 400) moments[2] = frame;
                if (moments[3] == null && ms - yawn >= 2200) moments[3] = frame;
                if (moments[4] == null && ms - yawn >= Act.YAWN.durationMillis() - 500) moments[4] = frame;
            }
            if (star != null && now == Act.SHOOTING_STAR) {
                if (moments[5] == null && ms - star >= 1500) moments[5] = frame;
                if (moments[6] == null && ms - star >= 3400) moments[6] = frame;
            }
            if (moments[6] != null && star != null && now == null && ms - star > Act.SHOOTING_STAR.durationMillis() + 4000) moments[7] = frame;
        }
        for (int i = 0; i < moments.length; i++) if (moments[i] == null) throw new IllegalStateException("The night misses moment " + i);
        return moments;
    }

    /**
     * The seed of the README's dance party in the storm: lightning comes at random, and this seed lets it flash during
     * the dance.
     */
    private static final long STORM_SEED = 3;

    /**
     * Every 40 ms of four acts at 320 by 200 for the README's animations, each in a folder named for its animation: the kickflip in
     * snow by day, Pixelguy at sunset, the dance party in a thunderstorm at night with a flash of lightning, and the
     * shooting star on a clear night. It names its acts rather than taking the newest, so the README keeps its pictures
     * when an act is added.
     */
    private static void writeReadmeActFrames(File dir) throws IOException {
        writeReadmeAct(new File(dir, "kickflip-in-snow"), stage(Act.KICKFLIP, Weather.SNOW, SunPosition.TYPICAL_DAY));
        writeReadmeAct(new File(dir, "pixelguy-at-sunset"), stage(Act.PIXELGUY, Weather.UNKNOWN, SunPosition.setting(1)));
        ActStage party = stage(Act.DANCE_PARTY, Weather.STORM, SunPosition.TYPICAL_NIGHT, STORM_SEED);
        if (onAnimationBeat(party.actFrames(), party.actStartMillis()).stream().noneMatch(LIGHTNING)) throw new IllegalStateException("No lightning flashes during the dance party; choose another STORM_SEED");
        writeReadmeAct(new File(dir, "dance-party-in-storm"), party);
        writeReadmeAct(new File(dir, "shooting-star"), stage(Act.SHOOTING_STAR, Weather.CLEAR_NIGHT, SunPosition.TYPICAL_NIGHT));
    }

    private static void writeReadmeAct(File dir, ActStage stage) throws IOException {
        writeActFrames(dir, stage, 320, 200);
    }

    /** The weathers in the order the weather sheets show them. */
    private static final Weather[] WEATHER_ROWS = {Weather.SUNNY, Weather.SNOW, Weather.RAIN, Weather.STORM, Weather.CLOUDY, Weather.FOG,
            Weather.PARTLY_CLOUDY, Weather.POURING, Weather.HAIL, Weather.SLEET, Weather.WINDY, Weather.CLEAR_NIGHT};

    /**
     * A row for every weather, by day and at night: the house in a pause and, where the weather has one, the moment that
     * shows it best (a hop of joy in the happy act, a tear in the sad one, a flinch at a flash of lightning) or else the
     * house in the middle of a dance, first under the day's sky and then under the night's.
     */
    private static void writeWeatherSheet(File file) throws IOException {
        int width = 240, height = 150, columns = 4;
        BufferedImage sheet = new BufferedImage(width * columns, height * WEATHER_ROWS.length, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        for (int row = 0; row < WEATHER_ROWS.length; row++) {
            Weather weather = WEATHER_ROWS[row];
            ShowFrame[] moments = {pausingIn(weather, SunPosition.TYPICAL_DAY, 6000, null), bestMomentOf(weather, SunPosition.TYPICAL_DAY),
                    pausingIn(weather, SunPosition.TYPICAL_NIGHT, 6000, null), bestMomentOf(weather, SunPosition.TYPICAL_NIGHT)};
            for (int column = 0; column < columns; column++) {
                g.drawImage(show(width, height, moments[column]), column * width, row * height, null);
            }
        }
        g.dispose();
        ImageIO.write(sheet, "png", file);
    }

    /**
     * A row for every weather, as on the weather sheet, the house in a pause, through the hours the day and night columns
     * leave out and on a portrait screen: at sunset (1 degree, setting) and at dusk (-5 degrees) at 240 by 150, then by
     * day, at sunset and at night at 150 by 240, each in the left part of its 240 px column.
     */
    private static void writeWeatherHoursSheet(File file) throws IOException {
        int[][] screens = {{240, 150}, {240, 150}, {150, 240}, {150, 240}, {150, 240}};
        SunPosition[] suns = {SunPosition.setting(1), SunPosition.setting(-5), SunPosition.TYPICAL_DAY, SunPosition.setting(1), SunPosition.TYPICAL_NIGHT};
        BufferedImage sheet = new BufferedImage(240 * screens.length, 240 * WEATHER_ROWS.length, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        for (int row = 0; row < WEATHER_ROWS.length; row++) {
            for (int column = 0; column < screens.length; column++) {
                ShowFrame frame = pausingIn(WEATHER_ROWS[row], suns[column], 6000, null);
                g.drawImage(show(screens[column][0], screens[column][1], frame), column * 240, row * 240, null);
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
                ShowAnimator animator = pausing();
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

    /** How far the moon's middle lies from the top and from the right edge of a screen of 1280 by 800, in pixels. */
    static final int MOON_INSET = 136;

    /**
     * The moon through a month, a column for every 45 degrees from new moon on: 240 px around it, as large as a screen of
     * 1280 by 800 shows it. Rows: from the north, from the south, then from the north in fog and at dusk, when it is faint.
     */
    private static void writeMoonSheet(File file) throws IOException {
        int columns = 8, cell = 240, width = 1280, height = 800;
        Weather[] weathers = {Weather.CLEAR_NIGHT, Weather.CLEAR_NIGHT, Weather.FOG, Weather.CLEAR_NIGHT};
        SunPosition[] suns = {SunPosition.TYPICAL_NIGHT, SunPosition.TYPICAL_NIGHT, SunPosition.TYPICAL_NIGHT, SunPosition.setting(-4)};
        BufferedImage sheet = new BufferedImage(cell * columns, cell * suns.length, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        for (int row = 0; row < suns.length; row++) {
            for (int column = 0; column < columns; column++) {
                MoonPhase phase = MoonPhase.at(column * 360.0 / columns);
                ShowFrame frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).seconds(20).weather(weathers[row]).sun(suns[row]).moon(row == 1 ? phase.fromSouth() : phase).build();
                g.drawImage(show(width, height, frame).getSubimage(width - MOON_INSET - cell / 2, MOON_INSET - cell / 2, cell, cell), column * cell, row * cell, null);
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
     * A column for each of {@link #SUN_STATES}, the house in a pause: rows a clear landscape screen at 240 by 150, a clear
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
                ShowFrame frame = pausingIn(weathers[row], SUN_STATES[column], 6000, null);
                g.drawImage(show(rows[row][0], rows[row][1], frame), column * 240, y, null);
            }
            y += rows[row][1];
        }
        g.dispose();
        ImageIO.write(sheet, "png", file);
    }

    /** The days the seasons' sheet shows, from 0 for 1 January: the four seasons in full, each followed by the middle of the passing to the next. */
    private static final int[] SEASON_DAYS = {114, 151, 199, 263, 299, 334, 19, 73};

    /**
     * The year, the house in a pause, a column for each of {@link #SEASON_DAYS}: 25 April, 1 June, 19 July, 21 September,
     * 27 October, 1 December, 20 January and 15 March, in the north. Rows: a calm, clear day as the lone leaf goes by, a
     * windy day, a windy sunset (1 degree), a clear night with the lone leaf and a windy night at 240 by 150, then the windy
     * day at 150 by 240, in the left part of its 240 px column.
     */
    private static void writeSeasonsSheet(File file) throws IOException {
        Weather[] weathers = {Weather.SUNNY, Weather.WINDY, Weather.WINDY, Weather.CLEAR_NIGHT, Weather.WINDY, Weather.WINDY};
        SunPosition[] suns = {SunPosition.TYPICAL_DAY, SunPosition.TYPICAL_DAY, SunPosition.setting(1), SunPosition.TYPICAL_NIGHT, SunPosition.TYPICAL_NIGHT, SunPosition.TYPICAL_DAY};
        BufferedImage sheet = new BufferedImage(240 * SEASON_DAYS.length, (weathers.length - 1) * 150 + 240, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        for (int row = 0; row < weathers.length; row++) {
            boolean portrait = row == weathers.length - 1;
            for (int column = 0; column < SEASON_DAYS.length; column++) {
                // 5 seconds into the lone leaf's way.
                ShowFrame frame = new ShowFrame.Builder().pose(Pose.NEUTRAL).seconds(125).weather(weathers[row]).sun(suns[row]).timeOfYear(TimeOfYear.at(SEASON_DAYS[column])).build();
                g.drawImage(portrait ? show(150, 240, frame) : show(240, 150, frame), column * 240, row * 150, null);
            }
        }
        g.dispose();
        ImageIO.write(sheet, "png", file);
    }

    /** How long the animation of a whole day lasts, and the sun's highest and lowest elevation in it, in degrees. */
    private static final long SUN_DAY_MS = 10_000;
    private static final double SUN_DAY_NOON = 55, SUN_DAY_MIDNIGHT = -25;

    /**
     * A whole day in {@link #SUN_DAY_MS}, every 40 ms, from midnight through sunrise, noon and sunset back to midnight:
     * the house in a pause while the sun climbs and sinks as the sine of its elevation follows the time of day.
     */
    private static void writeSunDayFrames(File dir) throws IOException {
        ShowAnimator animator = pausing();
        double high = Math.sin(Math.toRadians(SUN_DAY_NOON)), low = Math.sin(Math.toRadians(SUN_DAY_MIDNIGHT));
        int index = 0;
        for (long ms = 0; ms < SUN_DAY_MS; ms += 40) {
            double hourAngle = 2 * Math.PI * ms / SUN_DAY_MS - Math.PI;
            float elevation = (float) Math.toDegrees(Math.asin((high + low) / 2 + (high - low) / 2 * Math.cos(hourAngle)));
            ShowFrame pause = animator.frameAt(ms);
            ShowFrame frame = new ShowFrame.Builder().pose(pause.pose()).sway(pause.sway()).seconds(pause.seconds()).skyBodyMotion(pause.skyBodyMotion())
                    .sun(SunPosition.of(elevation, hourAngle < 0)).build();
            ImageIO.write(show(320, 200, frame), "png", new File(dir, String.format("f%04d.png", index++)));
        }
    }

    /** The moment that shows {@code weather} best under {@code sun}, or a dance where it has none. */
    private static ShowFrame bestMomentOf(Weather weather, SunPosition sun) {
        switch (weather) {
            case SUNNY: case SNOW: return momentOf(Act.HAPPY, weather, sun, frame -> frame.pose().offsetY() < -0.1f);
            case RAIN: case POURING: case SLEET: case HAIL: return momentOf(Act.SAD, weather, sun, frame -> frame.pose().tear().cycle() > 0.45f);
            case STORM: return pausingIn(weather, sun, 6000, LIGHTNING);
            default: return stage(Act.DANCE, weather, sun).frameInto(2600);
        }
    }

    /** {@code act} alone on a stage in {@code weather} under {@code sun}. */
    private static ActStage stage(Act act, Weather weather, SunPosition sun) {
        return stage(act, weather, sun, 3);
    }

    /** {@code act} alone on a stage in {@code weather} under {@code sun}, its show fixed by {@code seed}. */
    private static ActStage stage(Act act, Weather weather, SunPosition sun, long seed) {
        ActStage stage = stage(act, seed);
        stage.animator().setWeather(weather);
        stage.animator().setSun(sun);
        return stage;
    }

    /** The first frame of {@code act} that {@code moment} likes, in {@code weather} under {@code sun}. */
    private static ShowFrame momentOf(Act act, Weather weather, SunPosition sun, Predicate<ShowFrame> moment) {
        return stage(act, weather, sun).actFrames().stream().filter(moment).findFirst()
                .orElseThrow(() -> new IllegalStateException("No such moment of " + act + " in " + weather));
    }

    /** A show without acts, the house in a pause all along. */
    private static ShowAnimator pausing() {
        ShowAnimator animator = new ShowAnimator(new Random(SHOW_SEED));
        animator.setProgram(new ShowProgram(EnumSet.noneOf(Act.class), 15_000));
        return animator;
    }

    /** The house in a pause in {@code weather} under {@code sun} from {@code fromMs} on, at the first frame {@code moment} likes, if any. */
    private static ShowFrame pausingIn(Weather weather, SunPosition sun, long fromMs, Predicate<ShowFrame> moment) {
        ShowAnimator animator = pausing();
        animator.setWeather(weather);
        animator.setSun(sun);
        ShowFrame frame = null;
        for (long ms = 0; ms <= fromMs; ms += SHOW_STEP_MS) frame = animator.frameAt(ms);
        if (moment == null) return frame;
        for (long ms = fromMs; ms < fromMs + 60_000; ms += SHOW_STEP_MS) {
            frame = animator.frameAt(ms);
            if (moment.test(frame)) return frame;
        }
        throw new IllegalStateException("No such moment in " + weather);
    }

    /** Every 40 ms of several acts in a row, the pauses between them cut to a moment, at the kiosk's own pace. */
    private static void writeScreensaverFrames(File dir) throws IOException {
        ShowAnimator animator = new ShowAnimator(new Random(SHOW_SEED));
        animator.setProgram(new ShowProgram(EnumSet.allOf(Act.class), SHOW_PAUSE_MS));
        int index = 0, acts = 0;
        long pausingSince = 0;
        boolean playing = false;
        for (long ms = 0; acts < ANIMATION_ACTS || playing; ms += SHOW_STEP_MS) {
            ShowFrame frame = animator.frameAt(ms);
            boolean now = frame.act().isPresent();
            if (now && !playing) acts++;
            if (!now && playing) pausingSince = ms;
            playing = now;
            boolean shortPause = !now && ms - pausingSince < ANIMATION_PAUSE_MS && acts > 0;
            if ((now || shortPause) && onAnimationBeat(ms)) {
                ImageIO.write(show(320, 200, frame), "png", new File(dir, String.format("f%04d.png", index++)));
            }
        }
    }

    /** The screensaver's {@code frame} with the house as users see it by default. */
    private static BufferedImage show(int width, int height, ShowFrame frame) {
        return show(width, height, frame, STYLE);
    }

    private static BufferedImage show(int width, int height, ShowFrame frame, CasitaStyle style) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        SHOW.draw(new Java2DPainter(g), frame, style, width, height);
        g.dispose();
        return image;
    }

    /**
     * Every 40 ms of the scripted turn, full screen on the light backdrop, for the README's animation: the house in the middle
     * of the frame rather than as low as the kiosk puts it to leave room for the thought bubbles.
     */
    private static void writeFrames(File dir) throws IOException {
        CasitaAnimator animator = new CasitaAnimator(new Random(7));
        int index = 0;
        for (long ms = 0; ms < VoiceTurnScript.END_MS; ms += 20) {
            Pose pose = animator.poseAt(ms, VoiceTurnScript.phaseAt(ms), VoiceTurnScript.levelAt(ms), MouthDrive.VOICE_LEVEL);
            if (!onAnimationBeat(ms)) continue;
            BufferedImage frame = screen(360, 240, pose, STYLE, false, SunPosition.TYPICAL_DAY, true);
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

    /** The house's colors the voice light sheet shows: the default blue, a red and a yellow. */
    private static final int[] LIT_COLORS = {CasitaStyle.DEFAULT_BODY_COLOR, 0xFFE94F37, 0xFFF4C430};

    /**
     * The voice skin by the hour, a column for each of {@link #SUN_STATES}, as the screensaver's sun sheet has them. For
     * the default blue, a red and a yellow in turn a row on the dark backdrop, one on the light backdrop and one docked,
     * its card dark in the left half of the columns' cells and light in the right.
     */
    private static void writeVoiceLightSheet(File file) throws IOException {
        int width = 240, height = 150, card = 112;
        BufferedImage sheet = new BufferedImage(width * SUN_STATES.length, 3 * height * LIT_COLORS.length, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        int y = 0;
        for (int color : LIT_COLORS) {
            CasitaStyle style = CasitaStyle.of(color).withSoftLight(true);
            for (int column = 0; column < SUN_STATES.length; column++) {
                SunPosition sun = SUN_STATES[column];
                int x = column * width;
                for (int i = 0; i < 2; i++) {
                    boolean dark = i == 0;
                    g.drawImage(screen(width, height, Pose.NEUTRAL, style, dark, sun), x, y + i * height, null);
                    g.drawImage(docked(card, style, dark, sun), x + i * width / 2 + (width / 2 - card) / 2, y + 2 * height + (height - card) / 2, null);
                }
            }
            y += 3 * height;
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

    /** 256 by 256, the smiling house on a transparent background, flat, as the plugin's mark. */
    private static BufferedImage icon() {
        BufferedImage image = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        RENDERER.draw(new Java2DPainter(g), Pose.NEUTRAL, FLAT_STYLE, 128, 128, 210);
        g.dispose();
        return image;
    }

    /** The full screen look by a clear day, in the default blue. */
    private static BufferedImage screen(int width, int height, Pose pose, boolean dark) {
        return screen(width, height, pose, STYLE, dark, SunPosition.TYPICAL_DAY);
    }

    /** The full screen look: the backdrop and the figure with Voice Only's padding, as the kiosk draws it. */
    private static BufferedImage screen(int width, int height, Pose pose, CasitaStyle style, boolean dark, SunPosition sun) {
        return screen(width, height, pose, style, dark, sun, false);
    }

    /**
     * The full screen look, the figure as the kiosk places it or, if {@code centered}, raised by the drop the kiosk
     * gives it, the same size with its middle on the screen's.
     */
    private static BufferedImage screen(int width, int height, Pose pose, CasitaStyle style, boolean dark, SunPosition sun, boolean centered) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        if (dark) {
            g.setColor(new Color(SkinPalette.DARK_BACKDROP, true));
        } else {
            g.setPaint(new GradientPaint(0, 0, new Color(SkinPalette.LIGHT_BACKDROP_TOP, true), 0, height, new Color(SkinPalette.LIGHT_BACKDROP_BOTTOM, true)));
        }
        g.fillRect(0, 0, width, height);
        FigureFit fit = FigureFit.within(0, 0, width, height, FigureFit.FULL_SCREEN_PADDING);
        if (centered) g.translate(0, height / 2f - fit.centerY());
        VOICE.draw(new Java2DPainter(g), pose, style, fit, sun);
        g.dispose();
        return image;
    }

    /** The docked look: the card, {@code size} square, and the resting house in it, as the kiosk draws it. */
    private static BufferedImage docked(int size, CasitaStyle style, boolean dark, SunPosition sun) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = graphics(image);
        RoundRectangle2D card = new RoundRectangle2D.Float(0.5f, 0.5f, size - 1, size - 1, 2 * FigureFit.DOCKED_CARD_RADIUS, 2 * FigureFit.DOCKED_CARD_RADIUS);
        g.setColor(new Color(dark ? SkinPalette.DARK_CARD : SkinPalette.LIGHT_CARD, true));
        g.fill(card);
        g.setColor(new Color(dark ? SkinPalette.DARK_CARD_EDGE : SkinPalette.LIGHT_CARD_EDGE, true));
        g.draw(card);
        VOICE.draw(new Java2DPainter(g), Pose.NEUTRAL, style, FigureFit.within(0, 0, size, size, FigureFit.DOCKED_PADDING), sun);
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
