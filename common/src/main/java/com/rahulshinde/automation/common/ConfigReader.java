package com.rahulshinde.automation.common;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads runtime settings from environment variables, JVM properties, and a
 * classpath properties file.
 */
public final class ConfigReader {
	private static final String RESOURCE = "/config/test-data.properties";
	private static final Properties PROPERTIES = load();

	private ConfigReader() {
	}

	private static Properties load() {
		Properties values = new Properties();
		try (InputStream stream = ConfigReader.class.getResourceAsStream(RESOURCE)) {
			if (stream == null) {
				throw new IllegalStateException("Missing configuration resource: " + RESOURCE);
			}
			values.load(stream);
			return values;
		} catch (IOException e) {
			throw new IllegalStateException("Unable to load configuration: " + RESOURCE, e);
		}
	}

	public static String get(String key, String fallback) {
		String environmentValue = System.getenv(key);
		if (environmentValue != null && !environmentValue.isBlank())
			return environmentValue;
		return System.getProperty(key, PROPERTIES.getProperty(key, fallback));
	}

	/** Returns the URL selected by APP_ENV; blank means no external URL is configured. */
	public static String selectedEnvironmentUrl() {
		String selectedKey = get("APP_ENV", "STAGE_URL");
		return get(selectedKey, "");
	}
}
