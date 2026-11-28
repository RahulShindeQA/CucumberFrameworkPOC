package com.rahulshinde.automation.common;

import java.util.ArrayList;
import java.util.List;
import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class BrowserActions {
	private BrowserActions() {
	}

	public static void navigateTo(String url) {
		DriverManager.get().navigate().to(url);
	}

	public static void refresh() {
		DriverManager.get().navigate().refresh();
	}

	public static String currentUrl() {
		return DriverManager.get().getCurrentUrl();
	}

	public static String title() {
		return DriverManager.get().getTitle();
	}

	public static void openNewTab(String url) {
		WebDriver driver = DriverManager.get();
		driver.switchTo().newWindow(org.openqa.selenium.WindowType.TAB);
		driver.navigate().to(url);
	}

	public static void switchToTab(int index) {
		List<String> handles = new ArrayList<>(DriverManager.get().getWindowHandles());
		if (index < 0 || index >= handles.size()) {
			throw new IndexOutOfBoundsException("Tab index " + index + " outside 0.." + (handles.size() - 1));
		}
		DriverManager.get().switchTo().window(handles.get(index));
	}

	public static void closeCurrentTab() {
		DriverManager.get().close();
	}

	public static String switchToChildWindow(String parentHandle, int seconds) {
		WebDriver driver = DriverManager.get();
		new WebDriverWait(driver, Duration.ofSeconds(seconds))
				.until(current -> current.getWindowHandles().size() > 1);
		String childHandle = driver.getWindowHandles().stream()
				.filter(handle -> !handle.equals(parentHandle)).findFirst()
				.orElseThrow(() -> new IllegalStateException("No child window was opened."));
		driver.switchTo().window(childHandle);
		return childHandle;
	}

	public static void closeChildAndReturnTo(String parentHandle) {
		WebDriver driver = DriverManager.get();
		if (!driver.getWindowHandle().equals(parentHandle)) {
			driver.close();
		}
		driver.switchTo().window(parentHandle);
	}
}
