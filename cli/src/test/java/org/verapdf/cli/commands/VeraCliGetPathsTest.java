/*
 * This file is part of VeraPDF Library CLI, a module of the veraPDF project.
 * Copyright (c) 2015-2026, veraPDF Consortium <info@verapdf.org>
 * All rights reserved.
 *
 * VeraPDF Library CLI is free software: you can redistribute it and/or modify
 * it under the terms of either:
 *
 * The GNU General public license GPLv3+.
 * You should have received a copy of the GNU General Public License
 * along with VeraPDF Library CLI as the LICENSE.GPL file in the root of the source
 * tree.  If not, see http://www.gnu.org/licenses/ or
 * https://www.gnu.org/licenses/gpl-3.0.en.html.
 *
 * The Mozilla Public License MPLv2+.
 * You should have received a copy of the Mozilla Public License along with
 * VeraPDF Library CLI as the LICENSE.MPL file in the root of the source tree.
 * If a copy of the MPL was not distributed with this file, you can obtain one at
 * http://mozilla.org/MPL/2.0/.
 */
/**
 * 
 */
package org.verapdf.cli.commands;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.ParameterException;

/**
 * @author <a href="mailto:carl@openpreservation.org">Carl Wilson</a>
 *
 */
@SuppressWarnings("static-method")
public class VeraCliGetPathsTest {

    /**
     * Test method for
     * {@link org.verapdf.cli.commands.VeraCliArgParser#getPdfPaths()}.
     */
    @Test
    public final void testGetPathsDefault() {
        // Test default is empty list
        assertTrue(VeraCliArgParser.DEFAULT_ARGS.getPdfPaths().isEmpty());

        // Test that empty args don't change that
        VeraCliArgParser parser = new VeraCliArgParser();
        JCommander jCommander = VeraCliArgParserTest
                .initialiseJCommander(parser);
        jCommander.parse();
        assertEquals(VeraCliArgParser.DEFAULT_ARGS.getPdfPaths(),
                parser.getPdfPaths());

        // Test other flags & options don't change that
        parser = new VeraCliArgParser();
        jCommander = VeraCliArgParserTest.initialiseJCommander(parser);
        jCommander.parse("-l", "--success", "--format", "xml", "-h");
        assertEquals(VeraCliArgParser.DEFAULT_ARGS.getPdfPaths(), parser.getPdfPaths());
    }

    /**
     * Test method for
     * {@link org.verapdf.cli.commands.VeraCliArgParser#getPdfPaths()}.
     */
    @Test
    public final void testGetPaths() {
        VeraCliArgParser parser = new VeraCliArgParser();
        JCommander jCommander = VeraCliArgParserTest.initialiseJCommander(parser);

        // Test flag works
        jCommander.parse("path 1", "path 2", "path 3");
        assertNotEquals(parser.getPdfPaths(), VeraCliArgParser.DEFAULT_ARGS.getPdfPaths());
    
        // Test flag works with other options & flags
        parser = new VeraCliArgParser();
        jCommander = VeraCliArgParserTest.initialiseJCommander(parser);
        jCommander.parse("-l", "--success", "--format", "mrr", "-h", "path 1", "path 2", "path 3");
        assertNotEquals(parser.getPdfPaths(), VeraCliArgParser.DEFAULT_ARGS.getPdfPaths());
    }

    @Test
    public final void testUnknownOptionsAreNotTreatedAsFilePaths() {
        for (String option : new String[] { "-format", "--xformat" }) {
            VeraCliArgParser parser = new VeraCliArgParser();
            JCommander jCommander = VeraCliArgParserTest.initialiseJCommander(parser);
            String[] args = new String[] { option, "text", "test.pdf" };
            jCommander.parse(args);

            assertEquals(option, parser.getPdfPaths().get(0));
            try {
                parser.checkUnknownOptions(args);
                fail("Expected unknown option to be rejected: " + option);
            } catch (ParameterException e) {
                assertEquals("Unknown option: " + option, e.getMessage());
            }
        }
    }

    @Test
    public final void testDashPrefixedPdfAndZipPathsAreAllowed() {
        VeraCliArgParser parser = new VeraCliArgParser();
        JCommander jCommander = VeraCliArgParserTest.initialiseJCommander(parser);
        String[] args = new String[] { "-input.pdf", "--archive.zip" };
        jCommander.parse(args);

        parser.checkUnknownOptions(args);
        assertEquals(2, parser.getPdfPaths().size());
    }

    @Test
    public final void testUnknownOptionBeforeEndOfOptionsIsRejected() {
        VeraCliArgParser parser = new VeraCliArgParser();
        JCommander jCommander = VeraCliArgParserTest.initialiseJCommander(parser);
        String[] args = new String[] { "--nonpdfext", "-unknown", "--", "test.pdf" };
        jCommander.parse(args);

        try {
            parser.checkUnknownOptions(args);
            fail("Expected unknown option before -- to be rejected");
        } catch (ParameterException e) {
            assertEquals("Unknown option: -unknown", e.getMessage());
        }
    }

    @Test
    public final void testOperandsAfterEndOfOptionsAreNotCheckedAsOptions() {
        VeraCliArgParser parser = new VeraCliArgParser();
        JCommander jCommander = VeraCliArgParserTest.initialiseJCommander(parser);
        String[] args = new String[] { "--nonpdfext", "--", "good.pdf", "-missing" };
        jCommander.parse(args);

        parser.checkUnknownOptions(args);
        assertEquals(2, parser.getPdfPaths().size());
    }

}
