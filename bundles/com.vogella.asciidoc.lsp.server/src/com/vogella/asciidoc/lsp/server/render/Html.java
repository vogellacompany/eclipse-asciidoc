package com.vogella.asciidoc.lsp.server.render;

/** Escapes text for HTML. */
final class Html {

	private Html() {
	}

	static String escape(String s) {
		StringBuilder sb = new StringBuilder(s.length());
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			switch (c) {
			case '&' -> sb.append("&amp;");
			case '<' -> sb.append("&lt;");
			case '>' -> sb.append("&gt;");
			case '"' -> sb.append("&quot;");
			default -> sb.append(c);
			}
		}
		return sb.toString();
	}
}
