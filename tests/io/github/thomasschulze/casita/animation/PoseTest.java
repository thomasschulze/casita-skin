// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pose and its builder copy their fields by hand in several places. These tests find the fields by reflection, so a
 * field added to the pose is checked in every copy without touching the tests. The same reflection hands the other
 * tests every accent and every float field of a pose ({@link #accentsOf}, {@link #setAccent}, {@link #floatsOf}), so a
 * new accent is checked there too.
 */
public final class PoseTest {
    public static void main(String[] args) {
        aPoseAndItsBuilderHaveTheSameFields();
        theTestBuilderMovesEveryField();
        aBuilderBuildsEveryField();
        aBuilderTakesEveryFieldOfAPose();
        aBuilderTakesEveryFieldOfAnotherBuilder();
        aResetBuilderIsNeutral();
        theSquashIsReadBackFromTheScales();
        theHouseIsDrawnSquashedSizedAndTurned();
        everyAccentHasAGetterAndASetter();
        System.out.println("PoseTest passed");
    }

    static void aPoseAndItsBuilderHaveTheSameFields() {
        assert fieldsOf(Pose.class).keySet().equals(fieldsOf(Pose.Builder.class).keySet())
                : "Pose has " + fieldsOf(Pose.class).keySet() + ", its builder " + fieldsOf(Pose.Builder.class).keySet();
    }

    /** Guards the tests below: they only prove a field is copied if it is away from the neutral pose. */
    static void theTestBuilderMovesEveryField() {
        Map<String, Object> busy = valuesOf(everyFieldSet()), neutral = valuesOf(Pose.NEUTRAL);
        for (String name : busy.keySet()) assert !same(busy.get(name), neutral.get(name)) : name + " is still neutral";
    }

    static void aBuilderBuildsEveryField() {
        assertSameFields(everyFieldSet(), everyFieldSet().build(), "build");
    }

    static void aBuilderTakesEveryFieldOfAPose() {
        Pose busy = everyFieldSet().build();
        assertSameFields(busy, new Pose.Builder().set(busy), "set(Pose)");
        assertSameFields(busy, busy.toBuilder(), "toBuilder");
    }

    static void aBuilderTakesEveryFieldOfAnotherBuilder() {
        assertSameFields(everyFieldSet(), new Pose.Builder().set(everyFieldSet()), "set(Builder)");
    }

    /** reset() and a new builder must start from the same pose, so the two can never drift apart. */
    static void aResetBuilderIsNeutral() {
        assertSameFields(new Pose.Builder(), everyFieldSet().reset(), "reset");
        assertSameFields(Pose.NEUTRAL, everyFieldSet().reset().build(), "reset, built");
        assertSameFields(Pose.NEUTRAL, new Pose.Builder().build(), "new builder");
    }

    /** The helpers below reach every accent through its public getter and builder setter, so each must have both. */
    static void everyAccentHasAGetterAndASetter() {
        Pose busy = everyFieldSet().build();
        for (Map.Entry<String, Accent> entry : accentsOf(busy).entrySet()) {
            assert entry.getValue().equals(valuesOf(busy).get(entry.getKey())) : entry.getKey() + "() reads its field";
            Accent set = Accent.of(0.7f, 0.3f);
            assert accentsOf(setAccent(new Pose.Builder(), entry.getKey(), set).build()).get(entry.getKey()).equals(set)
                    : entry.getKey() + " has a setter that takes an Accent";
        }
    }

    /**
     * Every accent of {@code pose}, by name in declaration order, read through its public getter. Fails if it finds
     * none, so a test looping over them cannot pass by looping over nothing.
     */
    public static Map<String, Accent> accentsOf(Pose pose) {
        Map<String, Accent> accents = new LinkedHashMap<>();
        for (Field field : fieldsOf(Pose.class).values()) {
            if (field.getType() != Accent.class) continue;
            try {
                accents.put(field.getName(), (Accent) Pose.class.getMethod(field.getName()).invoke(pose));
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                throw new AssertionError("Pose has no public getter " + field.getName() + "()", e);
            }
        }
        if (accents.isEmpty()) throw new AssertionError("Pose has no field of type Accent");
        return accents;
    }

    /**
     * Sets the accent {@code name} of {@code builder}, in place, to {@code accent} through its public builder setter,
     * the one that takes an {@link Accent}, and returns the builder. A setter that also takes a level, as the sound
     * waves' does, gets the fullest, 1.
     */
    public static Pose.Builder setAccent(Pose.Builder builder, String name, Accent accent) {
        try {
            for (Method method : Pose.Builder.class.getMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (!method.getName().equals(name) || parameters.length == 0 || parameters[0] != Accent.class) continue;
                if (parameters.length == 1) return (Pose.Builder) method.invoke(builder, accent);
                if (parameters.length == 2 && parameters[1] == float.class) return (Pose.Builder) method.invoke(builder, accent, 1f);
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new AssertionError(e);
        }
        throw new AssertionError("Pose.Builder has no public setter " + name + "(Accent)");
    }

    /** Every float field of {@code pose}, by name in declaration order; not those inside its skateboard or legs. */
    public static Map<String, Float> floatsOf(Pose pose) {
        Map<String, Float> floats = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : valuesOf(pose).entrySet()) {
            if (entry.getValue() instanceof Float) floats.put(entry.getKey(), (Float) entry.getValue());
        }
        return floats;
    }

    /** A builder with every field away from the neutral pose, each float a different number. */
    private static Pose.Builder everyFieldSet() {
        Pose.Builder builder = new Pose.Builder();
        int n = 0;
        for (Field field : fieldsOf(Pose.Builder.class).values()) {
            float value = 0.1f + 0.0371f * ++n;
            Class<?> type = field.getType();
            Object filling;
            if (type == float.class) filling = value;
            else if (type == Accent.class) filling = Accent.of(value, value / 2);
            else if (type == MouthShape.class) filling = MouthShape.HMM;
            else if (type == Skateboard.class) filling = Skateboard.of(value, 0.05f, -0.03f, 12, 0.25f);
            else if (type == Disguise.class) filling = Disguise.of(value, 0.4f);
            else if (type == Legs.class) filling = Legs.of(value, -0.5f, Foot.of(-0.2f, 0.3f), Foot.of(0.1f, 1));
            else throw new AssertionError("PoseTest does not know how to fill " + field.getName() + " of type " + type);
            try {
                field.set(builder, filling);
            } catch (IllegalAccessException e) {
                throw new AssertionError(e);
            }
        }
        return builder;
    }

    /** Fails unless the two poses agree in every field, floats to the bit. */
    static void assertSamePose(Pose expected, Pose actual, String what) { assertSameFields(expected, actual, what); }

    /** Fails unless {@code expected} and {@code actual}, each a pose or a builder, agree in every field, floats to the bit. */
    private static void assertSameFields(Object expected, Object actual, String what) {
        Map<String, Object> e = valuesOf(expected), a = valuesOf(actual);
        for (String name : e.keySet()) assert same(e.get(name), a.get(name)) : what + ": " + name + " is " + a.get(name) + ", not " + e.get(name);
    }

    private static boolean same(Object x, Object y) {
        if (x instanceof Float && y instanceof Float) return Float.floatToIntBits((Float) x) == Float.floatToIntBits((Float) y);
        return x.equals(y);
    }

    private static Map<String, Object> valuesOf(Object poseOrBuilder) {
        Map<String, Object> values = new LinkedHashMap<>();
        try {
            for (Field field : fieldsOf(poseOrBuilder.getClass()).values()) values.put(field.getName(), field.get(poseOrBuilder));
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
        return values;
    }

    /** The instance fields of {@code type}, by name, in declaration order, made readable. */
    private static Map<String, Field> fieldsOf(Class<?> type) {
        Map<String, Field> fields = new LinkedHashMap<>();
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            fields.put(field.getName(), field);
        }
        return fields;
    }

    /** Size changes both ways alike, a turn neither, and none is a squash. */
    static void theHouseIsDrawnSquashedSizedAndTurned() {
        Pose.Builder builder = new Pose.Builder().scale(1.25f, 0.8f).size(0.5f);
        Pose pose = builder.build();
        assert Math.abs(pose.drawnScaleX() - 0.625f) < 1e-6f && Math.abs(pose.drawnScaleY() - 0.4f) < 1e-6f
                : pose.drawnScaleX() + ", " + pose.drawnScaleY();
        assert builder.drawnScaleX() == pose.drawnScaleX() && builder.drawnScaleY() == pose.drawnScaleY() : "the builder agrees";
        Pose solid = builder.turn(120).twist(-20).build();
        assert solid.drawnScaleX() == pose.drawnScaleX() && solid.drawnScaleY() == pose.drawnScaleY() && solid.squash() == pose.squash()
                : "a solid house turns without narrowing: " + solid.drawnScaleX();
        assert solid.turn() == 120 && solid.withoutBodyMotion().turn() == 0 : "its turn is a motion of the body";
        assert solid.twist() == -20 && solid.withoutBodyMotion().twist() == 0 : "and so is its twist";
        Pose still = pose.withoutBodyMotion();
        assert still.drawnScaleX() == 1 && still.drawnScaleY() == 1 : "at rest at its own size, facing you";
    }

    /** The squash a builder put in comes back out, whatever the house's size or turn. */
    static void theSquashIsReadBackFromTheScales() {
        for (float amount : new float[] {-0.15f, -0.03f, 0, 0.07f}) {
            Pose squashed = new Pose.Builder().squashOrStretch(amount).build();
            assert Math.abs(squashed.squash() - amount) < 1e-5f : amount + ": " + squashed.squash();
            Pose smallerAndTurned = new Pose.Builder().squashOrStretch(amount).size(0.8f).turn(120).build();
            assert Math.abs(smallerAndTurned.squash() - amount) < 1e-5f : "turned and smaller, " + amount + ": " + smallerAndTurned.squash();
        }
        assert new Pose.Builder().scale(0, 0).build().squash() == 0 : "squeezed to nothing";
    }
}
