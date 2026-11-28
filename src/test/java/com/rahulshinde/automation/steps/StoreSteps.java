package com.rahulshinde.automation.steps;

import java.nio.file.Path;
import java.util.List;

import org.testng.Assert;

import com.rahulshinde.automation.common.ExcelDataUtils;
import com.rahulshinde.automation.common.ConfigReader;
import com.rahulshinde.automation.context.TestContext;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class StoreSteps {
    private final TestContext context;

    public StoreSteps(TestContext context) { this.context = context; }

    @Given("the demo shop is open")
    public void theDemoShopIsOpen() { context.getStorePage().openDemoStore(context.getDemoUrl()); }

    @When("the customer adds {string} to the cart")
    public void theCustomerAddsToTheCart(String productName) { context.getStorePage().addItem(productName); }

    @Then("the cart count is {int}")
    public void theCartCountIs(int expectedCount) {
        Assert.assertEquals(Integer.parseInt(context.getStorePage().cartCount()), expectedCount);
    }

    @Then("the cart contains {string}")
    public void theCartContains(String productName) {
        Assert.assertTrue(context.getStorePage().cartItems().contains(productName),
                "Expected cart to contain: " + productName);
    }

    @When("the customer adds each product listed in the sample workbook")
    public void theCustomerAddsEachProductListedInTheSampleWorkbook() throws Exception {
		Path workbook = Path.of(ConfigReader.get("TESTDATA_PATH", "src/test/resources/data"), "products.xlsx");
        List<String> products = ExcelDataUtils.readColumn(workbook, "Products", 0).stream()
                .skip(1).filter(value -> !value.isBlank()).toList();
        context.setSampleProducts(products);
        products.forEach(context.getStorePage()::addItem);
    }

    @Then("the cart lists every product from the workbook")
    public void theCartListsEveryProductFromTheWorkbook() {
        String items = context.getStorePage().cartItems();
        Assert.assertNotNull(context.getSampleProducts(), "Workbook data was not loaded.");
        context.getSampleProducts().forEach(product -> Assert.assertTrue(items.contains(product),
                "Expected cart to contain workbook product: " + product));
    }
}
