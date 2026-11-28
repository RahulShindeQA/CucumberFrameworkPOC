package com.rahulshinde.automation.common;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/** Generic form operations shared by page objects. */
public final class FormActions {
	private FormActions() { }

	public static void sendText(By locator, String text, int seconds) {
		var field = WaitActions.waitForVisible(locator, seconds);
		field.clear();
		field.sendKeys(text);
	}

	public static void selectByVisibleText(By locator, String text, int seconds) {
		new Select(WaitActions.waitForVisible(locator, seconds)).selectByVisibleText(text);
	}

	public static void selectByValue(By locator, String value, int seconds) {
		new Select(WaitActions.waitForVisible(locator, seconds)).selectByValue(value);
	}

	public static String selectedText(By locator, int seconds) {
		return new Select(WaitActions.waitForVisible(locator, seconds)).getFirstSelectedOption().getText();
	}
}
