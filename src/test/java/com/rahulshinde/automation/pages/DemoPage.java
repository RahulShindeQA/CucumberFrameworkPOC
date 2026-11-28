package com.rahulshinde.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.rahulshinde.automation.common.BrowserActions;
import com.rahulshinde.automation.common.FormActions;
import com.rahulshinde.automation.common.WaitActions;

public class DemoPage {
	private static final int WAIT_SECONDS = 5;
	private static final By NAME = By.id("name");
	private static final By EMAIL = By.id("email");
	private static final By COUNTRY = By.id("country");
	private static final By SUBMIT = By.id("submit-form");
	private static final By CONFIRMATION = By.id("confirmation");
	private static final By POPUP_BUTTON = By.id("open-child");
	private static final By POPUP_HEADING = By.id("child-heading");
	private final WebDriver driver;

	public DemoPage(WebDriver driver) {
		this.driver = driver;
	}

	public void open(String baseUrl) {
		BrowserActions.navigateTo(baseUrl + "demo.html");
	}

	public void fillForm(String name, String email) {
		FormActions.sendText(NAME, name, WAIT_SECONDS);
		FormActions.sendText(EMAIL, email, WAIT_SECONDS);
	}

	public void selectCountry(String country) {
		FormActions.selectByVisibleText(COUNTRY, country, WAIT_SECONDS);
	}

	public String selectedCountry() {
		return FormActions.selectedText(COUNTRY, WAIT_SECONDS);
	}

	public void submitForm() {
		WaitActions.waitAndClick(SUBMIT, WAIT_SECONDS);
	}

	public String confirmation() {
		return WaitActions.waitForVisible(CONFIRMATION, WAIT_SECONDS).getText();
	}

	public String nameValue() {
		return driver.findElement(NAME).getAttribute("value");
	}

	public String emailValue() {
		return driver.findElement(EMAIL).getAttribute("value");
	}

	public String parentHandle() {
		return driver.getWindowHandle();
	}

	public void scrollToPopupButton() {
		WaitActions.scrollTo(POPUP_BUTTON, WAIT_SECONDS);
	}

	public void openChildWindow() {
		WaitActions.waitAndClick(POPUP_BUTTON, WAIT_SECONDS);
	}

	public String childHeading() {
		return WaitActions.waitForVisible(POPUP_HEADING, WAIT_SECONDS).getText();
	}

	public String title() {
		return BrowserActions.title();
	}

	public void closeChildAndReturn(String parentHandle) {
		BrowserActions.closeChildAndReturnTo(parentHandle);
	}

	public void switchToChild(String parentHandle) {
		BrowserActions.switchToChildWindow(parentHandle, WAIT_SECONDS);
	}
}
