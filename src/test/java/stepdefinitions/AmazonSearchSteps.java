package stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;	
import io.qameta.allure.Step;
import org.junit.Assert;
import pages.AmazonHomePage;
import pages.AmazonSearchResultsPage;
import pages.DriverManager;

import java.util.List;

/**
 * Step Definitions for both AmazonSearch.feature and AmazonPriceComparison.feature.
 */
public class AmazonSearchSteps {

    private AmazonHomePage          homePage;
    private AmazonSearchResultsPage searchResultsPage;
    private List<Double>            availableProductPrices;

    // ─────────────────────────────────────────────────────────────────────────
    // GIVEN
    // ─────────────────────────────────────────────────────────────────────────

    @Given("I launch the Amazon website")
    @Step("Launch Amazon website")
    public void iLaunchTheAmazonWebsite() {
        System.out.println("[Steps] Launching Amazon website...");
        homePage = new AmazonHomePage(DriverManager.getDriver());
        homePage.navigateTo();
        Allure.step("Amazon website launched successfully");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // WHEN
    // ─────────────────────────────────────────────────────────────────────────

    @When("I handle any popups or login dialogs that appear")
    @And("I handle any popups or login dialogs that appear")
    @Step("Handle popups and login dialogs")
    public void iHandleAnyPopupsOrLoginDialogsThatAppear() {
        System.out.println("[Steps] Handling popups...");
        homePage.handlePopupsAndDialogs();
        Allure.step("Popup/dialog handling complete");
    }

    @When("I search for {string}")
    @And("I search for {string}")
    @Step("Search for product: {product}")
    public void iSearchFor(String product) {
        System.out.println("[Steps] Searching for: " + product);
        searchResultsPage = homePage.searchForProduct(product);
        Allure.step("Searched for: " + product);
    }

    @And("I apply the sorting option {string}")
    @Step("Apply sort: {sortOption}")
    public void iApplyTheSortingOption(String sortOption) {
        System.out.println("[Steps] Applying sort: " + sortOption);
        Assert.assertNotNull("SearchResultsPage is null.", searchResultsPage);
        searchResultsPage.applySort(sortOption);
        Allure.step("Sort applied: " + sortOption);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // THEN — Search Feature Steps
    // ─────────────────────────────────────────────────────────────────────────

    @Then("the search results page should display results for {string}")
    @Step("Verify search results are displayed for: {keyword}")
    public void theSearchResultsPageShouldDisplayResultsFor(String keyword) {
        System.out.println("[Steps] Verifying results are displayed for: " + keyword);

        Assert.assertNotNull(
            "SearchResultsPage is null. Did the search step execute?",
            searchResultsPage
        );

        // Verify the page URL contains the keyword
        String currentUrl = searchResultsPage.getCurrentUrl();
        Assert.assertTrue(
            "URL does not reflect the search keyword '" + keyword + "'. URL: " + currentUrl,
            currentUrl.toLowerCase().contains(keyword.toLowerCase().replace(" ", "+"))
            || currentUrl.toLowerCase().contains(keyword.toLowerCase().replace(" ", "%20"))
            || currentUrl.toLowerCase().contains("k=")
        );

        // Verify at least one result card is present on the page
        int resultCount = searchResultsPage.getResultCount();
        Assert.assertTrue(
            "Expected at least 1 search result for '" + keyword + "', but found: " + resultCount,
            resultCount > 0
        );

        System.out.printf("[Steps] ✔ Found %d result(s) for '%s'.%n", resultCount, keyword);
        Allure.step(String.format("Search results verified: %d results for '%s'", resultCount, keyword));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // THEN — Price Comparison Feature Steps
    // ─────────────────────────────────────────────────────────────────────────

    @Then("I should be able to identify the first two available products for purchase")
    @Step("Identify first two available products")
    public void iShouldBeAbleToIdentifyTheFirstTwoAvailableProductsForPurchase() {
        System.out.println("[Steps] Identifying first two available products...");
        Assert.assertNotNull("SearchResultsPage is null.", searchResultsPage);

        availableProductPrices = searchResultsPage.getFirstTwoAvailableProductPrices();

        if (availableProductPrices.size() >= 1)
            Allure.step(String.format("Product 1 price: $%.2f", availableProductPrices.get(0)));
        if (availableProductPrices.size() >= 2)
            Allure.step(String.format("Product 2 price: $%.2f", availableProductPrices.get(1)));

        Assert.assertTrue(
            "Expected at least 2 available products, found: " + availableProductPrices.size() +
            ". Products may all be 'Currently unavailable' or prices could not be extracted.",
            availableProductPrices.size() >= 2
        );

        System.out.printf("[Steps] Found %d available product(s).%n", availableProductPrices.size());
    }

    @And("I verify that the price of the first available product is less than or equal to the second available product")
    @Step("Verify price order: product 1 ≤ product 2")
    public void iVerifyThatThePriceOfTheFirstAvailableProductIsLessThanOrEqualToTheSecond() {
        Assert.assertNotNull("availableProductPrices is null.", availableProductPrices);
        Assert.assertTrue(
            "Need at least 2 prices; found: " + availableProductPrices.size(),
            availableProductPrices.size() >= 2
        );

        double priceOne = availableProductPrices.get(0);
        double priceTwo = availableProductPrices.get(1);

        System.out.printf("[Steps] Price 1: $%.2f | Price 2: $%.2f%n", priceOne, priceTwo);
        Allure.step(String.format("Verifying $%.2f ≤ $%.2f", priceOne, priceTwo));

        Assert.assertTrue(
            String.format(
                "FAILED: Product 1 ($%.2f) > Product 2 ($%.2f). " +
                "Sort may not have applied correctly.", priceOne, priceTwo),
            priceOne <= priceTwo
        );

        System.out.printf("[Steps] ✔ PASSED: $%.2f ≤ $%.2f%n", priceOne, priceTwo);
    }
}