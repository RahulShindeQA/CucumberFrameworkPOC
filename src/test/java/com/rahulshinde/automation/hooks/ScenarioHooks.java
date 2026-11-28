package com.rahulshinde.automation.hooks;

import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.rahulshinde.automation.common.DriverManager;
import com.rahulshinde.automation.common.ConfigReader;
import com.rahulshinde.automation.common.ScreenshotUtils;
import com.rahulshinde.automation.context.BrowserStackTunnel;
import com.rahulshinde.automation.context.DemoSiteServer;
import com.rahulshinde.automation.context.TestContext;
import com.rahulshinde.automation.pages.StorePage;
import com.rahulshinde.automation.pages.DemoPage;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class ScenarioHooks {
	private static final Logger LOG = LogManager.getLogger(ScenarioHooks.class);
	private final TestContext context;

	public ScenarioHooks(TestContext context) {
		this.context = context;
	}

	@Before("@ui")
	public void startBrowser(Scenario scenario) {
		String browser = ConfigReader.get("BROWSER", "chrome");
		String runMode = ConfigReader.get("RUN_MODE", "local");
		context.setDemoSiteServer(DemoSiteServer.start());
		context.setDemoUrl(context.getDemoSiteServer().getBaseUrl(runMode.equalsIgnoreCase("browserstack")));
		if (runMode.equalsIgnoreCase("browserstack")) {
			context.setBrowserStackTunnel(new BrowserStackTunnel());
			context.getBrowserStackTunnel().start(ConfigReader.get("BROWSERSTACK_ACCESS_KEY", null));
		} else if (!runMode.equalsIgnoreCase("local")) {
			throw new IllegalArgumentException("RUN_MODE must be local or browserstack.");
		}
        context.setDriver(DriverManager.start(browser, runMode, scenario.getName()));
		context.setStorePage(new StorePage(context.getDriver()));
		context.setDemoPage(new DemoPage(context.getDriver()));
		LOG.info("Started {} in {} mode for {}", browser, runMode, scenario.getName());
	}

	@After("@ui")
	public void finishScenario(Scenario scenario) throws Exception {
		try {
			if (scenario.isFailed() && context.getDriver() != null) {
				byte[] screenshot = ScreenshotUtils.captureBytes();
				scenario.attach(screenshot, "image/png", "failure-screenshot");
				Path output = Path.of("target", "screenshots", safeName(scenario.getName()) + ".png");
				Files.createDirectories(output.getParent());
				Files.write(output, screenshot);
				LOG.error("Scenario failed: {}", scenario.getName());
			} else {
				LOG.info("Scenario finished: {} ({})", scenario.getName(), scenario.getStatus());
			}
			DriverManager.markRemoteStatus(!scenario.isFailed());
		} finally {
			DriverManager.quit();
			if (context.getBrowserStackTunnel() != null) {
				context.getBrowserStackTunnel().close();
				context.setBrowserStackTunnel(null);
			}
			if (context.getDemoSiteServer() != null) {
				context.getDemoSiteServer().close();
				context.setDemoSiteServer(null);
			}
			context.setDriver(null);
			context.setStorePage(null);
			context.setDemoPage(null);
			context.setDemoUrl(null);
		}
	}

	private String safeName(String name) {
		return name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
	}
}
