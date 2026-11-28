package com.rahulshinde.automation.common;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class WaitActions {
	private WaitActions() {
	}

	public static WebElement waitForVisible(By locator, int seconds) {
		return wait(seconds).until(ExpectedConditions.visibilityOfElementLocated(locator));
	}

	public static WebElement waitForClickable(By locator, int seconds) {
		return wait(seconds).until(ExpectedConditions.elementToBeClickable(locator));
	}

	public static WebElement waitForVisible(WebElement element, int seconds) {
		return wait(seconds).until(ExpectedConditions.visibilityOf(element));
	}

	public static WebElement waitForClickable(WebElement element, int seconds) {
		return wait(seconds).until(ExpectedConditions.elementToBeClickable(element));
	}

	public static void waitAndClick(By locator, int seconds) {
		waitForClickable(locator, seconds).click();
	}

	public static void waitAndClear(By locator, int seconds) {
		WebElement element = waitForVisible(locator, seconds);
		element.clear();
	}

	public static void waitAndClick(WebElement element, int seconds) {
		waitForClickable(element, seconds).click();
	}

	public static void waitAndClear(WebElement element, int seconds) {
		waitForVisible(element, seconds).clear();
	}

	public static boolean isVisible(By locator, int seconds) {
		try {
			return waitForVisible(locator, seconds).isDisplayed();
		} catch (org.openqa.selenium.TimeoutException e) {
			return false;
		}
	}

	public static boolean isClickable(By locator, int seconds) {
		try {
			return waitForClickable(locator, seconds).isEnabled();
		} catch (org.openqa.selenium.TimeoutException e) {
			return false;
		}
	}

	public static void clickWithJavaScript(WebElement element) {
		((JavascriptExecutor) DriverManager.get()).executeScript("arguments[0].click();", element);
	}

	public static void clickWithJavaScript(By locator) {
		clickWithJavaScript(DriverManager.get().findElement(locator));
	}

	public static void clearWithJavaScript(WebElement element) {
		((JavascriptExecutor) DriverManager.get()).executeScript("arguments[0].value = '';", element);
	}

	public static void clearWithJavaScript(By locator) {
		clearWithJavaScript(DriverManager.get().findElement(locator));
	}

	public static void scrollTo(WebElement element) {
		((JavascriptExecutor) DriverManager.get()).executeScript("arguments[0].scrollIntoView({block:'center'});",
				element);
	}

	public static void scrollTo(By locator, int seconds) {
		scrollTo(waitForVisible(locator, seconds));
	}

	public static void scrollToBottom() {
		((JavascriptExecutor) DriverManager.get()).executeScript("window.scrollTo(0, document.body.scrollHeight);");
	}

	private static WebDriverWait wait(int seconds) {
		return new WebDriverWait(DriverManager.get(), Duration.ofSeconds(seconds));
	}
}
