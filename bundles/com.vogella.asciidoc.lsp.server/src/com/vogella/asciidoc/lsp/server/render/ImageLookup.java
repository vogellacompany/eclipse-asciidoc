package com.vogella.asciidoc.lsp.server.render;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Finds the file of an image target, shared by the preview and the editor features so that they agree.
 */
public final class ImageLookup {

	/** Tried in order when an image is not found through {@code imagesdir}. */
	private static final List<String> FALLBACK_DIRS = List.of("images", "img");

	private ImageLookup() {
	}

	/** Returns the normalized path of the image, or null when there is no such file. */
	public static Path find(Path baseDir, String imagesdir, String target) {
		Set<String> dirs = new LinkedHashSet<>();
		dirs.add(imagesdir == null ? "" : imagesdir);
		dirs.addAll(FALLBACK_DIRS);
		for (String dir : dirs) {
			try {
				Path path = Path.of(dir, target);
				if (baseDir != null) {
					path = baseDir.resolve(path).normalize();
				}
				if (Files.isRegularFile(path)) {
					return path;
				}
			} catch (InvalidPathException e) {
				// not a file name on this platform, such as a URL on Windows
			}
		}
		return null;
	}
}
