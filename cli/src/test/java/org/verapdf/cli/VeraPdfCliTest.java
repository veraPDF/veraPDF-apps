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
package org.verapdf.cli;

import org.junit.Test;
import org.verapdf.apps.GreenfieldCliWrapper;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class VeraPdfCliTest {

	@Test
	public void testUnknownOptionExitsWithBadParams() throws Exception {
		CliResult result = runCli("--xformat", "text", "test.pdf");
		assertEquals(CliConstants.ExitCodes.BAD_PARAMS.value, result.exitCode);
		assertTrue(result.output, result.output.contains("Unknown option: --xformat"));
	}

	@Test
	public void testDashPrefixedDirectoryIsAcceptedForRecursiveProcessing() throws Exception {
		File reportsDirectory = new File("-reports-" + System.nanoTime());
		File pdf = new File(reportsDirectory, "report.pdf");
		assertTrue(reportsDirectory.mkdir());

		try {
			Files.copy(new File(getClass().getResource("/veraPDFtest-pass-a.pdf").toURI()).toPath(), pdf.toPath());
			CliResult result = runCli("--off", "--recurse", reportsDirectory.getName());
			assertEquals(CliConstants.ExitCodes.VALID.value, result.exitCode);
		} finally {
			Files.deleteIfExists(pdf.toPath());
			Files.deleteIfExists(reportsDirectory.toPath());
		}
	}

	@Test
	public void testEndOfOptionsAllowsDashPrefixedMissingFileOperand() throws Exception {
		String missingPath = "-missing";
		assertFalse(new File(missingPath).exists());
		String pdfPath = new File(getClass().getResource("/veraPDFtest-pass-a.pdf").toURI()).getAbsolutePath();

		CliResult result = runCli("--off", "--nonpdfext", "--", pdfPath, missingPath);
		assertEquals(CliConstants.ExitCodes.IO_EXCEPTION.value, result.exitCode);
		assertTrue(result.output, result.output.contains("doesn't exist."));
	}

	@Test
	public void testArgumentFileAfterEndOfOptionsAllowsDashPrefixedMissingFileOperand() throws Exception {
		File argumentFile = File.createTempFile("verapdf-cli-args", ".txt");
		String missingPath = "-missing-" + System.nanoTime();
		String pdfPath = new File(getClass().getResource("/veraPDFtest-pass-a.pdf").toURI()).getAbsolutePath();
		Files.write(argumentFile.toPath(), Arrays.asList(missingPath, pdfPath), StandardCharsets.UTF_8);

		try {
			CliResult result = runCli("--off", "--nonpdfext", "--", "@" + argumentFile.getAbsolutePath());
			assertEquals(CliConstants.ExitCodes.IO_EXCEPTION.value, result.exitCode);
			assertTrue(result.output, result.output.contains(missingPath));
			assertTrue(result.output, result.output.contains("doesn't exist."));
		} finally {
			Files.deleteIfExists(argumentFile.toPath());
		}
	}

	@Test
	public void testEndOfOptionsInsideArgumentFileAllowsDashPrefixedMissingFileOperand() throws Exception {
		File argumentFile = File.createTempFile("verapdf-cli-args", ".txt");
		String missingPath = "-missing-" + System.nanoTime();
		String pdfPath = new File(getClass().getResource("/veraPDFtest-pass-a.pdf").toURI()).getAbsolutePath();
		Files.write(argumentFile.toPath(), Arrays.asList("--", pdfPath, missingPath), StandardCharsets.UTF_8);

		try {
			CliResult result = runCli("--off", "--nonpdfext", "@" + argumentFile.getAbsolutePath());
			assertEquals(CliConstants.ExitCodes.IO_EXCEPTION.value, result.exitCode);
			assertTrue(result.output, result.output.contains(missingPath));
			assertTrue(result.output, result.output.contains("doesn't exist."));
		} finally {
			Files.deleteIfExists(argumentFile.toPath());
		}
	}

	private static CliResult runCli(String... args) throws Exception {
		File javaBin = new File(new File(System.getProperty("java.home"), "bin"),
				File.separatorChar == '\\' ? "java.exe" : "java");
		String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
		File output = File.createTempFile("verapdf-cli-test", ".log");
		Process process = null;
		try {
			List<String> command = new ArrayList<>(Arrays.asList(javaBin.getAbsolutePath(), "-cp", classpath,
					GreenfieldCliWrapper.class.getName()));
			command.addAll(Arrays.asList(args));
			process = new ProcessBuilder(command)
					.redirectErrorStream(true)
					.redirectOutput(output)
					.start();
			assertTrue("veraPDF CLI did not exit for " + Arrays.toString(args), process.waitFor(30, TimeUnit.SECONDS));
			String cliOutput = new String(Files.readAllBytes(output.toPath()), StandardCharsets.UTF_8);
			return new CliResult(process.exitValue(), cliOutput);
		} finally {
			if (process != null && process.isAlive()) {
				process.destroyForcibly();
			}
			if (!output.delete()) {
				output.deleteOnExit();
			}
		}
	}

	private static final class CliResult {
		private final int exitCode;
		private final String output;

		private CliResult(int exitCode, String output) {
			this.exitCode = exitCode;
			this.output = output;
		}
	}
}
