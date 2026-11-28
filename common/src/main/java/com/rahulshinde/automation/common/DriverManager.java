package com.rahulshinde.automation.common;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

public final class DriverManager {
	private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
	private static final ThreadLocal<Boolean> REMOTE = ThreadLocal.withInitial(() -> false);

	private DriverManager() {
	}

	public static WebDriver start(String browser, String runMode, String scenarioName) {
		boolean headless = Boolean.parseBoolean(ConfigReader.get("HEADLESS", "true"));
		quit();
		WebDriver driver = runMode.equalsIgnoreCase("browserstack") ? startRemote(browser, scenarioName)
				: startLocal(browser, headless);
		REMOTE.set(runMode.equalsIgnoreCase("browserstack"));
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(
				Long.parseLong(ConfigReader.get("IMPLICIT_WAIT", "0"))));
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(
				Long.parseLong(ConfigReader.get("PAGE_LOAD_TIMEOUT", "20"))));
		if (!headless || runMode.equalsIgnoreCase("browserstack"))
			driver.manage().window().maximize();
		DRIVER.set(driver);
		return driver;
	}

	public static WebDriver get() {
		WebDriver driver = DRIVER.get();
		if (driver == null)
			throw new IllegalStateException("Browser has not been started for this scenario.");
		return driver;
	}

	public static void quit() {
		WebDriver driver = DRIVER.get();
		if (driver != null) {
			try {
				driver.quit();
			} finally {
				DRIVER.remove();
				REMOTE.remove();
			}
		}
	}

	public static void markRemoteStatus(boolean passed) {
		if (Boolean.TRUE.equals(REMOTE.get()) && DRIVER.get() instanceof RemoteWebDriver remote) {
			String status = passed ? "passed" : "failed";
			((JavascriptExecutor) remote).executeScript(
					"browserstack_executor: {\"action\":\"setSessionStatus\",\"arguments\":{\"status\":\"" + status
							+ "\",\"reason\":\"Cucumber scenario result\"}}");
		}
	}

	private static WebDriver startLocal(String browser, boolean headless) {
		return switch (browser.toLowerCase(Locale.ROOT)) {
		case "firefox" -> new FirefoxDriver(firefoxOptions(headless));
		case "edge" -> new EdgeDriver(edgeOptions(headless));
		case "chrome" -> new ChromeDriver(chromeOptions(headless, true));
		default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
		};
	}

	private static WebDriver startRemote(String browser, String scenarioName) {
		String username = ConfigReader.get("BROWSERSTACK_USERNAME", null);
		String accessKey = ConfigReader.get("BROWSERSTACK_ACCESS_KEY", null);
		if (username == null || username.isBlank() || accessKey == null || accessKey.isBlank()) {
			throw new IllegalStateException(
					"Set BROWSERSTACK_USERNAME and BROWSERSTACK_ACCESS_KEY to use remote mode.");
		}
		Map<String, Object> options = new HashMap<>();
		options.put("os", ConfigReader.get("BROWSERSTACK_OS", "Windows"));
		options.put("osVersion", ConfigReader.get("BROWSERSTACK_OS_VERSION", "11"));
		options.put("browserVersion", ConfigReader.get("BROWSERSTACK_BROWSER_VERSION", "latest"));
		options.put("buildName", ConfigReader.get("BROWSERSTACK_BUILD", "Cucumber Framework POC"));
		options.put("sessionName", scenarioName);
		options.put("local", true);
		MutableCapabilities capabilities = switch (browser.toLowerCase(Locale.ROOT)) {
		case "firefox" -> firefoxOptions(false);
		case "edge" -> edgeOptions(false);
		case "chrome" -> chromeOptions(false, false);
		default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
		};
		capabilities.setCapability("browserstack.local", true);
		capabilities.setCapability("bstack:options", options);
		try {
			String user = encodeCredential(username);
			String key = encodeCredential(accessKey);
			return new RemoteWebDriver(new URL("https://" + user + ":" + key + "@hub-cloud.browserstack.com/wd/hub"),
					capabilities);
		} catch (MalformedURLException e) {
			throw new IllegalStateException("Invalid remote browser endpoint.", e);
		}
	}

	private static String encodeCredential(String value) {
		return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
	}

	private static ChromeOptions chromeOptions(boolean headless, boolean local) {
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--window-size=1440,1000", "--disable-notifications");
		if (local) {
			if (Boolean.parseBoolean(ConfigReader.get("DOCKER_BROWSER", "false")))
				options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
			String binaryPath = ConfigReader.get("CHROME_BINARY_PATH", null);
			if (binaryPath != null && !binaryPath.isBlank())
				options.setBinary(binaryPath);
		}
		if (headless)
			options.addArguments("--headless=new");
		return options;
	}

	private static FirefoxOptions firefoxOptions(boolean headless) {
		FirefoxOptions options = new FirefoxOptions();
		if (headless)
			options.addArguments("-headless");
		return options;
	}

	private static EdgeOptions edgeOptions(boolean headless) {
		EdgeOptions options = new EdgeOptions();
		options.addArguments("--window-size=1440,1000", "--disable-notifications");
		if (headless)
			options.addArguments("--headless=new");
		return options;
	}
}
