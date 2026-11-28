package com.rahulshinde.automation.steps;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.testng.Assert;

import com.rahulshinde.automation.context.TestContext;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class DemoSteps {
	private final TestContext context;
	private String parentHandle;
	private List<Integer> scores;

	public DemoSteps(TestContext context) {
		this.context = context;
	}

	@Given("the interaction demo page is open")
	public void theInteractionDemoPageIsOpen() {
		context.getDemoPage().open(context.getDemoUrl());
	}

	@When("the visitor submits this profile:")
	public void theVisitorSubmitsThisProfile(DataTable table) {
		Map<String, String> profile = table.asMaps(String.class, String.class).stream()
				.collect(Collectors.toMap(row -> row.get("field"), row -> row.get("value")));
		context.getDemoPage().fillForm(profile.get("name"), profile.get("email"));
		context.getDemoPage().selectCountry(profile.get("country"));
		Assert.assertEquals(context.getDemoPage().selectedCountry(), profile.get("country"));
		context.getDemoPage().submitForm();
	}

	@Then("the profile form shows a confirmation for {string} in {string}")
	public void theProfileFormShowsAConfirmation(String name, String country) {
		Assert.assertEquals(context.getDemoPage().confirmation(), "Thanks, " + name + " (" + country + ")");
	}

	@When("the visitor scrolls down and opens the child window")
	public void theVisitorScrollsAndOpensChildWindow() {
		parentHandle = context.getDemoPage().parentHandle();
		context.getDemoPage().scrollToPopupButton();
		context.getDemoPage().openChildWindow();
		context.getDemoPage().switchToChild(parentHandle);
	}

	@Then("the child window shows {string}")
	public void theChildWindowShows(String heading) {
		Assert.assertEquals(context.getDemoPage().childHeading(), heading);
	}

	@When("the visitor closes the child window")
	public void theVisitorClosesTheChildWindow() {
		context.getDemoPage().closeChildAndReturn(parentHandle);
	}

	@Then("the original demo page is active")
	public void theOriginalDemoPageIsActive() {
		Assert.assertEquals(context.getDemoPage().title(), "Automation Interaction Demo");
	}

	@Given("the score rows are:")
	public void theScoreRowsAre(DataTable table) {
		scores = table.asMaps(String.class, String.class).stream().map(row -> Integer.parseInt(row.get("score")))
				.toList();
	}

	@When("scores below {int} are removed and the rest are sorted")
	public void removeLowScoresAndSort(int threshold) {
		scores = scores.stream().filter(score -> score >= threshold).sorted().toList();
	}

	@Then("the remaining scores are {string}")
	public void remainingScoresAre(String expected) {
		String actual = scores.stream().map(String::valueOf).collect(Collectors.joining(","));
		Assert.assertEquals(actual, expected);
	}

	@Then("the total of the remaining scores is {int}")
	public void totalIs(int expected) {
		int total = scores.stream().reduce(0, Integer::sum);
		Assert.assertEquals(total, expected);
	}

	@Then("the number of remaining scores is {int}")
	public void remainingCountIs(int expected) {
		Assert.assertEquals(scores.size(), expected);
	}
}
