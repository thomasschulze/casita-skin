// SPDX-License-Identifier: Apache-2.0
package io.github.thomasschulze.casita.screensaver;

import java.time.OffsetDateTime;
import java.util.OptionalLong;

public final class IsoInstantTest {
    public static void main(String[] args) {
        readsHomeAssistantsAndKioskSatellitesTimes();
        refusesWhatIsNoTime();
        System.out.println("IsoInstantTest passed");
    }

    static void readsHomeAssistantsAndKioskSatellitesTimes() {
        String[] times = {"2026-12-19T06:31:08+00:00", "2026-12-18T07:11:20.123Z", "2026-12-18T07:11:20.123456+00:00", "2026-03-29T02:30:00+01:00",
                "2026-07-01T23:59:59-05:30", "2024-02-29T12:00:00Z", "1970-01-01T00:00:00Z", "1969-12-31T23:59:59Z", "2100-03-01T00:00:00+14:00"};
        for (String time : times) {
            assert IsoInstant.parse(time).equals(OptionalLong.of(OffsetDateTime.parse(time).toInstant().toEpochMilli())) : time;
        }
        assert IsoInstant.parse("2026-12-18 07:11:20+0100").equals(IsoInstant.parse("2026-12-18T07:11:20+01:00")) : "a space and a short offset";
        assert IsoInstant.parse("2026-12-18T07:11+01").equals(IsoInstant.parse("2026-12-18T07:11:00+01:00")) : "no seconds, hours only";
        assert IsoInstant.parse(" 2026-12-18T07:11:20Z ").isPresent() : "around blanks";
    }

    static void refusesWhatIsNoTime() {
        for (Object text : new Object[] {null, 42, "", "soon", "2026-12-18", "2026-12-18T07:11:20", "2026-13-18T07:11:20Z", "2026-12-18T24:00:00Z",
                "2026-12-32T07:11:20Z", "2026-12-18T07:61:20Z"}) {
            assert !IsoInstant.parse(text).isPresent() : String.valueOf(text);
        }
    }
}
