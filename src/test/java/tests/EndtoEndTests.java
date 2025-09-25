package tests;

import config.BaseClass;
import data.TestData;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;


import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.PaymentsPage;
import pages.ProductsPage;


@Feature("E2E Checkout Flows")
@Story("Verify shopping cart checkout from multiple categories")
public class EndtoEndTests extends BaseClass {
    HomePage homePage;

    @BeforeMethod
    public void setup() {
        homePage = new HomePage(page);
        homePage.navigateToLogin();
    }

    @Test(description = "Checkout via Men's category with random socks")
    public void EndToEndFlow_001() {

        homePage.navigateMenLink();

        ProductsPage products = new ProductsPage(page);
        products.chooseRandomCategory();
        products.addProducts(2);
        products.clickCartbag();
        products.verifyCartAndCheckout();

        PaymentsPage paymentsPage = new PaymentsPage(page);
        paymentsPage.fillInDetails(TestData.EMAIL,TestData.FIRST_NAME,TestData.LAST_NAME,
                TestData.STREET,TestData.HOUSE_NO,TestData.POSTCODE,TestData.CITY,TestData.COUNTRY,TestData.REGION,TestData.PHONE, TestData.ADDITIONTXT);

    }

    @Test(description = "Checkout via Women's category with random socks")
    public void EndToEndFlow_002() {

        homePage.navigateWomenLink();

        ProductsPage products = new ProductsPage(page);
        products.chooseRandomCategory();
        products.addProducts(2);
        products.clickCartbag();
        products.verifyCartAndCheckout();

        PaymentsPage paymentsPage = new PaymentsPage(page);
        paymentsPage.fillInDetails(TestData.EMAIL,TestData.FIRST_NAME,TestData.LAST_NAME,
                TestData.STREET,TestData.HOUSE_NO,TestData.POSTCODE,TestData.CITY,TestData.COUNTRY,TestData.REGION,TestData.PHONE,TestData.ADDITIONTXT);
    }

    @Test(description = "Checkout via Hot & New category with random socks")
    public void EndToEndFlow_003() {

        homePage.navigateArtLink();

        ProductsPage products = new ProductsPage(page);
        products.addProducts(2);
        products.clickCartbag();
        products.verifyCartAndCheckout();

        PaymentsPage paymentsPage = new PaymentsPage(page);
        paymentsPage.fillInDetails(TestData.EMAIL,TestData.FIRST_NAME,TestData.LAST_NAME,
                TestData.STREET,TestData.HOUSE_NO,TestData.POSTCODE,TestData.CITY,TestData.COUNTRY,TestData.REGION,TestData.PHONE,TestData.ADDITIONTXT);
    }


    @Test(description = "Checkout multiple selected socks by manual selection checkout method")
    public void EndToEndFlow_004() {

        homePage.navigateArtLink();

        ProductsPage products = new ProductsPage(page);
        products.chooseSockByName("Fuzzy Unibrow");
        products.chooseRandomSize();
        products.clickAddToCartBtn();
        products.closeModelBox();

        products.goBack();

        products.chooseSockByName("Super Princess");
        products.chooseRandomSize();
        products.clickAddToCartBtn();
        products.clickViewShoppingCart();
        products.verifyCartAndCheckout();

        PaymentsPage paymentsPage = new PaymentsPage(page);
        paymentsPage.fillInDetails(TestData.EMAIL,TestData.FIRST_NAME,TestData.LAST_NAME,
                TestData.STREET,TestData.HOUSE_NO,TestData.POSTCODE,TestData.CITY,TestData.COUNTRY,TestData.REGION,TestData.PHONE,TestData.ADDITIONTXT);
    }

}
