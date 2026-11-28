package com.rahulshinde.automation.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class FileActions {
	private FileActions() {
	}

	public static Path createFolder(Path folder) throws IOException {
		return Files.createDirectories(folder);
	}

	public static Path createRunFolder(Path parent) throws IOException {
		String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
		return createFolder(parent.resolve("run-" + stamp));
	}
}
