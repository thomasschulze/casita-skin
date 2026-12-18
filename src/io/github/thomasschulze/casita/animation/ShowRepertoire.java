// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.animation;

/**
 * What the show plays when: decides the {@link ShowMode} and gives the user's program narrowed for it. Works the
 * programs out once per program, so the animator can ask every frame. Immutable.
 */
final class ShowRepertoire {
    private final ShowProgram program;
    private final ShowProgram usualProgram;
    private final ShowProgram musicProgram;
    private final ShowProgram nightRestProgram;

    ShowRepertoire(ShowProgram program) {
        if (program == null) throw new IllegalArgumentException("program is required");
        this.program = program;
        this.usualProgram = program.forUsualShow();
        this.musicProgram = program.forMusic();
        this.nightRestProgram = usualProgram.forNightRest();
    }

    /** The user's program, as given. */
    ShowProgram program() { return program; }

    /**
     * The kind of show to play. The night rest goes first, whether music plays or not: the house sleeps through it.
     * Otherwise {@link ShowMode#MUSIC} while music plays and the program has a dance, and {@link ShowMode#USUAL} if
     * not: without a dance music changes nothing.
     */
    ShowMode modeFor(boolean nightRest, boolean musicPlaying) {
        if (nightRest) return ShowMode.NIGHT_REST;
        return musicPlaying && !musicProgram.tricks().isEmpty() ? ShowMode.MUSIC : ShowMode.USUAL;
    }

    /** The program for {@code mode}: every act but those that need music, the dances with short rests, or the night rest's. */
    ShowProgram programFor(ShowMode mode) {
        switch (mode) {
            case USUAL: return usualProgram;
            case MUSIC: return musicProgram;
            case NIGHT_REST: return nightRestProgram;
            default: throw new IllegalStateException("no program for " + mode);
        }
    }
}
