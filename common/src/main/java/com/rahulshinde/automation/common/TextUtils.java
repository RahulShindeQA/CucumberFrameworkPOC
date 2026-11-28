package com.rahulshinde.automation.common;

public final class TextUtils {
	private TextUtils() {
	}

	public static boolean assertTextEquals(String actual, String expected) {
		if (expected == null ? actual != null : !expected.equals(actual)) {
			throw new AssertionError("Text did not match. Expected <" + expected + "> but was <" + actual + ">");
		}
		return true;
	}

	public static boolean assertIntEquals(int actual, int expected) {
		if (actual != expected) {
			throw new AssertionError("Integer did not match. Expected <" + expected + "> but was <" + actual + ">");
		}
		return true;
	}

	public static boolean assertDecimalEquals(double actual, double expected, double tolerance) {
		if (Math.abs(actual - expected) > tolerance) {
			throw new AssertionError("Decimal did not match. Expected <" + expected + "> but was <" + actual + ">");
		}
		return true;
	}

	public static boolean contains(String actual, String expectedPart) {
		return actual != null && actual.contains(expectedPart);
	}

	public static int add(int left, int right) {
		return left + right;
	}

	public static double add(double left, double right) {
		return left + right;
	}

	public static int toInt(String value) {
		return Integer.parseInt(value.trim());
	}

	public static int toInt(double value) {
		return (int) value;
	}

	public static double toDecimal(String value) {
		return Double.parseDouble(value.trim());
	}

	public static String toText(double value) {
		return Double.toString(value);
	}
}
