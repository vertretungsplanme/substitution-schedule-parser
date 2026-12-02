/*
 * substitution-schedule-parser - Java library for parsing schools' substitution schedules
 * Copyright (c) 2016 Johan v. Forstner
 *
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package me.vertretungsplan.utils;

import me.vertretungsplan.objects.Substitution;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * {@link SubstitutionTextUtils#getTimeText(Substitution)}: the display text the apps and widgets
 * render, built from the optional lesson times. The format lives here, not in the consumers.
 */
public class SubstitutionTimeTextTest {

    private static Substitution withTimes(String start, String end) {
        Substitution substitution = new Substitution();
        substitution.setStartTime(start);
        substitution.setEndTime(end);
        return substitution;
    }

    @Test
    public void joinsBothTimes() {
        assertEquals("08:00 bis 08:45 Uhr", withTimes("08:00", "08:45").getTimeText());
    }

    @Test
    public void showsTheSingleSide() {
        assertEquals("08:00 Uhr", withTimes("08:00", null).getTimeText());
        assertEquals("08:45 Uhr", withTimes(null, "08:45").getTimeText());
    }

    @Test
    public void nullWithoutTimes() {
        assertNull(withTimes(null, null).getTimeText());
    }

    @Test
    public void blankAndPlaceholderCountAsMissing() {
        assertNull(withTimes("", " ").getTimeText());
        assertNull(withTimes("---", "---").getTimeText());
        assertEquals("08:00 Uhr", withTimes("08:00", "---").getTimeText());
    }

    @Test
    public void trimsTheValues() {
        assertEquals("08:00 bis 08:45 Uhr", withTimes(" 08:00 ", " 08:45 ").getTimeText());
    }

    @Test
    public void startTimeWithoutZeroPadding() {
        assertEquals("1:00 bis 10:00 Uhr", withTimes("1:00", "10:00").getTimeText());
    }

    @Test
    public void doesNotDoubleTheUhrSuffix() {
        assertEquals("08:00 Uhr bis 08:45 Uhr", withTimes("08:00 Uhr", "08:45 Uhr").getTimeText());
        assertEquals("08:00 Uhr", withTimes(null, "08:00 Uhr").getTimeText());
    }
}
