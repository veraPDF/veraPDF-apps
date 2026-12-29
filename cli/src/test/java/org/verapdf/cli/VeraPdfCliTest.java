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
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class VeraPdfCliTest {

	@Test
	public void testUnknownOptionExitsWithBadParams() throws Exception {
		File javaBin = new File(new File(System.getProperty("java.home"), "bin"),
				File.separatorChar == '\\' ? "java.exe" : "java");
		String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
		File output = File.createTempFile("verapdf-cli-unknown-option", ".log");
		Process process = null;
		try {
			process = new ProcessBuilder(javaBin.getAbsolutePath(), "-cp", classpath,
					GreenfieldCliWrapper.class.getName(), "--xformat", "text", "test.pdf")
					.redirectErrorStream(true)
					.redirectOutput(output)
					.start();
			assertTrue("veraPDF CLI did not exit", process.waitFor(30, TimeUnit.SECONDS));
			assertEquals(CliConstants.ExitCodes.BAD_PARAMS.value, process.exitValue());

			String cliOutput = new String(Files.readAllBytes(output.toPath()), StandardCharsets.UTF_8);
			assertTrue(cliOutput, cliOutput.contains("Unknown option: --xformat"));
		} finally {
			if (process != null && process.isAlive()) {
				process.destroyForcibly();
			}
			if (!output.delete()) {
				output.deleteOnExit();
			}
		}
	}
}
