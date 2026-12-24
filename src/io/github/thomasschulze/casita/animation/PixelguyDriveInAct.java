// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import static io.github.thomasschulze.casita.animation.SportsCarRide.BURNOUT_AT_MS;
import static io.github.thomasschulze.casita.animation.SportsCarRide.LAUNCH_AT_MS;
import static io.github.thomasschulze.casita.animation.SportsCarRide.STOPS_AT_MS;

/**
 * Pixelguy races in with a sports car and brakes to a full stop right in front of the house, which leaps up with a gasp,
 * leans in and runs its eyes along the car to its nose. He looks at us, revs the engine, burns the tires and shoots off to
 * the right (see {@link SportsCarRide}): the house starts at each rev, leans away from the burnout with its eyes
 * narrowed, whips round after him and hops for joy.
 */
final class PixelguyDriveInAct implements Choreography {
    /** When its eyes dart to the engine's roar. */
    static final long NOTICES_AT_MS = 200;
    /** The gasp as the car comes to its stop, the dip that leads into it, and how long the amazement lasts. */
    static final long GASP_AT_MS = STOPS_AT_MS - 155, DIP_MS = 140, AMAZED_MS = 1500;
    /** How long the eyes and the stretch take to pop past their size and settle back onto it. */
    private static final long POP_MS = 220;
    /** How much bigger the eyes grow, and how much taller the house. */
    private static final float EYES_GROW = 0.4f, GROWS = 0.09f;
    /** When it looks the car over, and how far along it its eyes go, in house widths. */
    static final long LOOKS_IT_OVER_AT_MS = GASP_AT_MS + 800, LOOKS_IT_OVER_MS = 1200;
    private static final float ALONG = 0.45f;
    /** When the car passes the middle, and how long the body takes to swing after it. */
    static final long PASSES_AT_MS = LAUNCH_AT_MS + Math.round(1000 * Math.sqrt(-SportsCarRide.STOP_X / SportsCarRide.LAUNCH));
    private static final long SWING_MS = 350;
    /** When it hops for joy. */
    static final long HOPS_AT_MS = PASSES_AT_MS + 700;
    static final long DURATION_MS = HOPS_AT_MS + 1150;

    @Override public long durationMillis() { return DURATION_MS; }

    @Override public SportsCar sportsCarAt(long ms) { return SportsCarRide.at(ms); }

    @Override public void shape(long ms, Pose.Builder pose) {
        long heard = ms - NOTICES_AT_MS, gasp = ms - GASP_AT_MS;
        if (heard <= 0) return;
        float on = Easing.window(ms, DURATION_MS, 300, 600);
        float noticed = Easing.smooth(heard / 130f) * on;
        float amazed = Easing.window(gasp, AMAZED_MS, 100, 600);
        // Not through window, which never passes 1: the pop overshoots, then fades as the amazement does.
        float pop = Easing.backOut(gasp / (float) POP_MS) * Easing.smooth((AMAZED_MS - gasp) / 600f);
        float dip = Easing.bump((gasp + DIP_MS) / (float) DIP_MS);
        float revved = Easing.bumps(ms, SportsCarRide.REVS_AT_MS, 320);
        float smoked = Easing.window(ms - BURNOUT_AT_MS, PASSES_AT_MS - BURNOUT_AT_MS, 200, 200);
        float after = Easing.smooth((ms - PASSES_AT_MS - 200) / 300f) * on;
        float whipped = Easing.bump((ms - PASSES_AT_MS + 200) / 600f);

        // The eyes stay on the car, but for the look along it; the body follows, a moment later.
        float x = SportsCarRide.xAt(ms) + ALONG * Easing.bump((ms - LOOKS_IT_OVER_AT_MS) / (float) LOOKS_IT_OVER_MS);
        pose.look(Easing.mix(pose.lookX(), PixelguyWatch.aside(x), noticed), Easing.mix(pose.lookY(), 0.5f, noticed));
        float bodyNoticed = Easing.smooth((heard - PixelguyWatch.BODY_BEHIND_MS) / 250f) * on;
        float away = Easing.smooth((ms - BURNOUT_AT_MS) / 250f);
        float swung = Easing.backOut((ms - PASSES_AT_MS - 50) / (float) SWING_MS);
        PixelguyWatch.leanToward(pose, (-1 + 1.9f * away + 0.4f * swung) * bodyNoticed);

        // The gasp throws it up and back before it leans in.
        Hop.shape(gasp, 0.8f, pose);
        float jerk = Easing.bump(gasp / 420f);
        pose.bend(pose.bend() + 7 * jerk - 3 * dip);
        pose.squashOrStretch(GROWS * pop - 0.03f * dip - 0.05f * revved);
        pose.sparkles(Accent.during(gasp - 60, 1500, 80, 600));
        pose.tilt(pose.tilt() + 0.5f * smoked * Easing.wave(ms / 1000f, 0.08f));

        float brows = Math.max(noticed * (1 - after), 0);
        pose.brows(brows).browLift(Math.max(pop, Math.max(0.4f * noticed * (1 - after), Math.max(revved, whipped))));
        pose.eyeSize(pose.eyeSize() * (1 + Math.max(EYES_GROW * pop, 0.15f * Math.max(revved, whipped))));
        pose.eyeOpenness(pose.eyeOpenness() * (1 - 0.45f * smoked) * (1 - 0.3f * dip));
        pose.eyeSmile(Math.max(pose.eyeSmile(), 0.85f * after));
        if (amazed > 0.2f) pose.mouth(MouthShape.ROUND).mouthOpenness(0.3f + 0.6f * amazed);
        else if (revved > 0.3f) pose.mouth(MouthShape.ROUND).mouthOpenness(0.25f + 0.25f * revved);
        else if (smoked > 0.2f) pose.mouth(MouthShape.OPEN).mouthOpenness(0.55f * smoked).mouthWidth(0.7f);

        Hop.shape(ms - HOPS_AT_MS, 0.8f, pose);
    }
}
