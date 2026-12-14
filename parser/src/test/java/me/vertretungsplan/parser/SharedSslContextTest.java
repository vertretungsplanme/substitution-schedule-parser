/*
 * substitution-schedule-parser - Java library for parsing schools' substitution schedules
 * Copyright (c) 2026 Johan v. Forstner
 *
 * This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0.
 * If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package me.vertretungsplan.parser;

import org.junit.Test;

import javax.net.ssl.SSLContext;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

public class SharedSslContextTest {
    @Test
    public void createsTheContextOnlyOnce() throws Exception {
        SSLContext first = BaseParser.getSharedSslContext();
        assertNotNull(first);
        assertNotNull(first.getSocketFactory());
        assertSame(first, BaseParser.getSharedSslContext());
    }

    @Test
    public void concurrentCallersGetTheSameContext() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Callable<SSLContext>> tasks = new ArrayList<>();
            for (int i = 0; i < 32; i++) {
                tasks.add(BaseParser::getSharedSslContext);
            }
            SSLContext expected = BaseParser.getSharedSslContext();
            for (Future<SSLContext> result : pool.invokeAll(tasks)) {
                assertSame(expected, result.get());
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
