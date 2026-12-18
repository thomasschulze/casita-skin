// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pose and its builder copy their fields by hand in several places. These tests find the fields by reflection, so a
 * field added to the pose is checked in every copy without touching the tests.
 */
public final class PoseTest {
    public static void main(String[] args) {
        aPoseAndItsBuilderHaveTheSameFields();
        theTestBuilderMovesEveryField();
        aBuilderBuildsEveryField();
        aBuilderTakesEveryFieldOfAPose();
        aBuilderTakesEveryFieldOfAnotherBuilder();
        aResetBuilderIsNeutral();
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
            else if (type == Legs.class) filling = Legs.of(value, -0.5f, Foot.at(-0.2f, 0.3f), Foot.at(0.1f, 1));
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
}
