package com.rahulshinde.automation.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public final class ScreenshotUtils {
    private ScreenshotUtils() { }

    public static byte[] captureBytes() {
        return ((TakesScreenshot) DriverManager.get()).getScreenshotAs(OutputType.BYTES);
    }

    public static Path save(String fileName) throws IOException {
        Path folder = FileActions.createFolder(Path.of("target", "screenshots"));
        Path file = folder.resolve(fileName + ".png");
        Files.write(file, captureBytes());
        return file;
    }
}
