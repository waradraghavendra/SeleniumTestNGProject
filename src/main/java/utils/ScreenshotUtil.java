package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public final class ScreenshotUtil {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private ScreenshotUtil() {
    }

    public static Path capture(WebDriver driver, String testName) throws IOException {
        Path directory = Path.of("target", "screenshots").toAbsolutePath();
        Files.createDirectories(directory);
        String safeName = testName.replaceAll("[^A-Za-z0-9._-]", "_");
        String filename = safeName + "-" + TIMESTAMP.format(LocalDateTime.now())
                + "-thread-" + Thread.currentThread().getId() + ".png";
        Path destination = directory.resolve(filename);
        Path source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
        return Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }
}
