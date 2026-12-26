package com.vogella.asciidoc.lsp.server.render;

/** Generates the ids of sections without an explicit one, which cross-references and the preview must agree on. */
public final class SectionIds {

	private SectionIds() {
	}

	public static String of(String title) {
		String id = title.toLowerCase().replaceAll("[^a-z0-9]+", "_");
		return "_" + id.replaceAll("^_+", "").replaceAll("_+$", "");
	}
}
