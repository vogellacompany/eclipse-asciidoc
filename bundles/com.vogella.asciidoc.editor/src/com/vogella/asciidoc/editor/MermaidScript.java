package com.vogella.asciidoc.editor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.eclipse.core.runtime.ILog;
import org.eclipse.swt.SWTException;
import org.eclipse.swt.browser.Browser;

/**
 * Renders the Mermaid diagrams of a loaded preview page with the bundled mermaid.js.
 * The script is run in the page after it has loaded, rather than referenced from the page,
 * because a page set through {@link Browser#setText(String)} cannot load local files.
 */
final class MermaidScript {

	private static final String RESOURCE = "/mermaid/mermaid.min.js";

	private static String script;

	private MermaidScript() {
	}

	/** Runs mermaid.js on the page, then restores the scroll position, which the diagrams shift. */
	static void renderDiagrams(Browser browser, Double scrollY) {
		String source = script();
		if (source == null) {
			return;
		}
		// execute() returns false on GTK although the script runs, so the result is not checked.
		browser.execute(source);
		String restoreScroll = scrollY != null ? "window.scrollTo(0, " + scrollY + ");" : "";
		try {
			browser.evaluate("""
					mermaid.initialize({ startOnLoad: false,
					  theme: matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'default' });
					mermaid.run({ querySelector: 'pre.mermaid' })
					  .catch(console.error)
					  .finally(() => { %s });
					""".formatted(restoreScroll));
		} catch (SWTException e) {
			ILog.of(MermaidScript.class).error("Could not run mermaid.js on the page", e);
		}
	}

	private static synchronized String script() {
		if (script == null) {
			try (InputStream in = MermaidScript.class.getResourceAsStream(RESOURCE)) {
				if (in == null) {
					ILog.of(MermaidScript.class).error("Missing " + RESOURCE);
					return null;
				}
				// The bundle's last statement evaluates to the mermaid object, which WebKit cannot
				// return to SWT. Ending with undefined avoids that.
				script = new String(in.readAllBytes(), StandardCharsets.UTF_8) + "\n;undefined;";
			} catch (IOException e) {
				ILog.of(MermaidScript.class).error("Could not read " + RESOURCE, e);
				return null;
			}
		}
		return script;
	}
}
