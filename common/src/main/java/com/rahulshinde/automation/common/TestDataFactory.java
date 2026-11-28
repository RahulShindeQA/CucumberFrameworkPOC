package com.rahulshinde.automation.common;

import java.util.UUID;

public final class TestDataFactory {
	private TestDataFactory() {
	}

	public static String emailAddress() {
		return "demo+" + UUID.randomUUID().toString().substring(0, 8) + "@example.invalid";
	}

	public static String identifier() {
		return "DEMO-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
	}
}
