package tests;

import config.BaseClass;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.PaymentsPage;
import pages.ProductsPage;

@Feature("Validation Tests")
@Story("Verify error and warning messages for cart and shipping form")
public class ValidationTests extends BaseClass {
    HomePage homePage;

    @BeforeMethod
    public void setup() {
        homePage = new HomePage(page);
        homePage.navigateToLogin();
    }

    @Test(description = "Show error when sock size is not selected")
    public void ValidationTests_001() {

        homePage.navigateArtLink();

        ProductsPage products = new ProductsPage(page);

        products.chooseSockByName("Fuzzy Unibrow");
        products.clickAddCartBtn();
        products.verifyAlertMessage("Please select a value for ‘Size’");

    }

    @Test(description = "Verify unique field warnings on checkout")
    public void ValidationTests_002() {

        homePage.navigateArtLink();

        ProductsPage products = new ProductsPage(page);

        products.chooseSockByName("Fuzzy Unibrow");
        products.chooseRandomSize();
        products.clickAddToCartBtn();
        products.clickViewShoppingCart();
        products.verifyCartAndCheckout();

        PaymentsPage paymentsPage = new PaymentsPage(page);

    }

    @Test(description = "Verify error messages for all mandatory fields")
    public void ValidationTests_003() {

        homePage.navigateArtLink();

        ProductsPage products = new ProductsPage(page);

        products.chooseSockByName("Fuzzy Unibrow");
        products.chooseRandomSize();
        products.clickAddToCartBtn();
        products.clickViewShoppingCart();
        products.verifyCartAndCheckout();

        PaymentsPage paymentsPage = new PaymentsPage(page);
        paymentsPage.clickNextBtn();
        paymentsPage.errorMessage("email");
        paymentsPage.errorMessage("firstname");
        paymentsPage.errorMessage("lastname");
        paymentsPage.errorMessage("street");
        paymentsPage.errorMessage("houseNumber");
        paymentsPage.errorMessage("postcode");
        paymentsPage.errorMessage("city");

        paymentsPage.verifyAlertMessage("Please select a shipping method");

        paymentsPage.setEmailAndBlur("Test");
        paymentsPage.verifyAlertMessage("Please enter a valid email address");

        paymentsPage.setPhoneNumberAndBlur("Test");
        paymentsPage.verifyAlertMessage("Invalid phone number");

        paymentsPage.setHouseNumberAndBlur("Test");
        paymentsPage.verifyAlertMessage("Please provide a valid house number");

    }
}
