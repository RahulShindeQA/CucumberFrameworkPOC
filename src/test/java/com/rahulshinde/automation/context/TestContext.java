package com.rahulshinde.automation.context;

import java.util.List;

import org.openqa.selenium.WebDriver;

import com.rahulshinde.automation.pages.StorePage;
import com.rahulshinde.automation.pages.DemoPage;

public class TestContext {
	private WebDriver driver;
	private StorePage storePage;
	private DemoPage demoPage;
	private DemoSiteServer demoSiteServer;
	private BrowserStackTunnel browserStackTunnel;
	private String demoUrl;
	private List<String> sampleProducts;

	public WebDriver getDriver() {
		return driver;
	}

	public void setDriver(WebDriver driver) {
		this.driver = driver;
	}

	public StorePage getStorePage() {
		return storePage;
	}

	public void setStorePage(StorePage storePage) {
		this.storePage = storePage;
	}

	public DemoPage getDemoPage() {
		return demoPage;
	}

	public void setDemoPage(DemoPage demoPage) {
		this.demoPage = demoPage;
	}

	public DemoSiteServer getDemoSiteServer() {
		return demoSiteServer;
	}

	public void setDemoSiteServer(DemoSiteServer demoSiteServer) {
		this.demoSiteServer = demoSiteServer;
	}

	public BrowserStackTunnel getBrowserStackTunnel() {
		return browserStackTunnel;
	}

	public void setBrowserStackTunnel(BrowserStackTunnel browserStackTunnel) {
		this.browserStackTunnel = browserStackTunnel;
	}

	public String getDemoUrl() {
		return demoUrl;
	}

	public void setDemoUrl(String demoUrl) {
		this.demoUrl = demoUrl;
	}

	public List<String> getSampleProducts() {
		return sampleProducts;
	}

	public void setSampleProducts(List<String> sampleProducts) {
		this.sampleProducts = sampleProducts;
	}
}
