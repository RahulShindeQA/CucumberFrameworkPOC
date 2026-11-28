package com.rahulshinde.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.rahulshinde.automation.common.WaitActions;

public class StorePage {
	private static final By CART_COUNT = By.id("cart-count");
	private static final By CART_ITEMS = By.id("cart-items");
	private final WebDriver driver;

	public StorePage(WebDriver driver) {
		this.driver = driver;
	}

	public void openDemoStore(String url) {
		driver.get(url);
	}

	public void addItem(String productName) {
		By addButton = By.cssSelector("[data-product='" + cssEscape(productName) + "']");
		WaitActions.waitAndClick(addButton, 5);
	}

	public String cartCount() {
		return WaitActions.waitForVisible(CART_COUNT, 5).getText();
	}

	public String cartItems() {
		return WaitActions.waitForVisible(CART_ITEMS, 5).getText();
	}

	private String cssEscape(String value) {
		return value.replace("\\", "\\\\").replace("'", "\\'");
	}
}
