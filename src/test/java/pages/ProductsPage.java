package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.LoadState;
import io.qameta.allure.Step;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class ProductsPage {

    private final Page page;
    private Locator choiceCategory;
    private Locator productsCategory;
    private Locator sizeCategory;
    private Locator sockLink;
    private Locator viewShoppingCart;
    private Locator productlbl;
    private Locator productSizelbl;
    private Locator productPrizelbl;
    private Locator grandTotallbl;
    private Locator grandTotalVatlbl;
    private Locator checkOutBtn;
    private Locator cartBagbtn;
    private Locator closeBtn;
    private Locator addToCartBtn;

    private List<Product> addedProducts;
    public ProductsPage(Page page)
    {
        this.page = page;
        this.choiceCategory =page.locator("div.CategoryHeroNav-categories a");
        this.productsCategory=page.locator("div.ProductListItemsBase-root a.ProductListItem-root");
        this.sizeCategory = page.locator(".ActionCard-root.sizeMedium.colorPrimary");
        this.addToCartBtn = page.locator("button[type='submit']:has-text('Add to Cart')");
        this.closeBtn = page.locator("[href*='/_next/static/media/close']");
        this.viewShoppingCart = page.locator("a#view-shopping-cart-button");
        this.productlbl = page.locator(".MuiTypography-h3.MuiTypography-gutterBottom");
        this.productSizelbl = page.locator(".ActionCard-details.selected");
        this.productPrizelbl = page.locator(".ProductPagePrice-finalPrice span");
        this.grandTotallbl = page.locator(".CartTotals-costsGrandTotal span");
        this.grandTotalVatlbl = page.locator(".CartTotals-costsTax span");
        this.checkOutBtn = page.locator("a#cart-start-checkout");
        this.cartBagbtn = page.locator("[href='/cart']");
        this.addedProducts = new ArrayList<>();
    }

    public void goBack() {
        page.goBack();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        page.waitForTimeout(5000);
    }

    public class Product {
        String name;
        String size;
        double price;

        Product(String name, String size, double price) {
            this.name = name;
            this.size = size;
            this.price = price;
        }
    }
    @Step("Add Products using random category, random size and add to cart")
    public void addProducts(int count) {
        while(count>0)
        {
            chooseRandomSock();
            chooseRandomSize();
            clickAddToCartBtn();
            closeModelBox();
            goBack();
            count--;
        }

    }

    public void chooseRandomCategory()
    {
        this.chooseRandomProduct(choiceCategory);

    }

    public void chooseRandomSock()
    {
        this.chooseRandomProduct(productsCategory);
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

    }

    public void chooseRandomSize()
    {

        sizeCategory.first().waitFor();

        Locator enabledSizes = page.locator("div.MuiButtonBase-root[role='button']:not(.Mui-disabled):visible");

        int count = enabledSizes.count();

        if (count > 0) {
            int randomIndex = new Random().nextInt(count);
            Locator randomSize = enabledSizes.nth(randomIndex);
            assertThat(randomSize).isVisible();
            randomSize.click();
        }
    }

    public void clickAddCartBtn()
    {
        page.waitForTimeout(5000);
        this.addToCartBtn.click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);;
    }


    public void chooseRandomProduct(Locator elementLocator)
    {   page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        elementLocator.first().waitFor();
        int count = elementLocator.count();

        int randomIndex = new Random().nextInt(count);
        elementLocator.nth(randomIndex).click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }
    public void chooseSockByName(String sockName)
    {
        this.sockLink = page.locator("a:has-text(\"" + sockName + "\")");
        sockLink.waitFor();
        sockLink.click();
    }

    @Step("Add socks to cart and store in a list")
    public void clickAddToCartBtn()
    {
        page.waitForTimeout(5000);
        String priceText = productPrizelbl.textContent();
        priceText = priceText.replace("$", "").trim();
        double price = Double.parseDouble(priceText);
        assertThat(productlbl).containsText("size");
        addedProducts.add(new Product(productlbl.textContent(), productSizelbl.textContent(), price));
        verifyAPIResponse();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);;
    }


    public void verifyAPIResponse()
    {
        page.waitForTimeout(5000);

        Response response = page.waitForResponse(
                resp -> resp.url().endsWith("/api/graphql") && resp.request().postData().contains("addProductsToCart"),
                () -> {
                    this.addToCartBtn.click();
                }
        );

        String json = response.text();
        validateAddProductsToCart(json);
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);;
    }

    public void validateAddProductsToCart(String jsonResponse) {

        // Parse the JSON string into a JSONObject
        JSONObject responseJson = new JSONObject(jsonResponse);

        // Navigate the JSON path to get to the cart data
        JSONObject cartData = responseJson.getJSONObject("data")
                .getJSONObject("addProductsToCart")
                .getJSONObject("cart");

        // Extract the actual values
        int actualQuantity = cartData.getInt("total_quantity");
        double actualGrandTotal = cartData.getJSONObject("prices")
                .getJSONObject("grand_total")
                .getDouble("value");

        // Define the expected values for validation
        int expectedQuantity =0;
        double expectedGrandTotal =0;

        for(int i=0;i<addedProducts.size();i++)
        {
            expectedQuantity +=1;
            if (addedProducts.get(i).name.contains("Y"))
            {
                expectedGrandTotal += addedProducts.get(i).price * 0.80;
            }
            else
            {
                expectedGrandTotal+=addedProducts.get(i).price;
            }

        }
        double roundedActualGrandTotal = Math.round(actualGrandTotal * 100.0) / 100.0;
        double roundedExpectedGrandTotal = Math.round(expectedGrandTotal * 100.0) / 100.0;

        if (actualQuantity == expectedQuantity) {
            System.out.println("Total quantity matches. Expected: " + expectedQuantity + ", Found: " + actualQuantity);
        } else {
            System.err.println("Total quantity mismatch. Expected: " + expectedQuantity + ", Found: " + actualQuantity);
        }

        // Perform the grand total validation
        if (roundedActualGrandTotal == roundedExpectedGrandTotal) {
            System.out.println("Grand total value matches. Expected: " + expectedGrandTotal + ", Found: " + actualGrandTotal);
        } else {
            System.err.println("Grand total value mismatch. Expected: " + expectedGrandTotal + ", Found: " + actualGrandTotal);
        }
    }
    @Step("Close modal open on add carts button")
    public void closeModelBox()
    {
        closeBtn.last().waitFor();
        closeBtn.last().click();
        assertThat(closeBtn.last()).isHidden();

    }
    @Step("Navigate to Shopping cart page")
    public void clickViewShoppingCart()
    {
        this.viewShoppingCart.click();

    }
    @Step("Navigate to Shopping cart page")
    public void clickCartbag()
    {
        this.cartBagbtn.click();
    }

    public double calculateCartTotal() {
        double total = 0.0;

        for (Product product : addedProducts) {
            total += product.price;
        }
        return total;
    }

    @Step("Verify alert message in Cart page")
    public void verifyAlertMessage(String expectedAlertMessage) {
        Locator alertMessage = page.getByText(expectedAlertMessage);
        assertThat(alertMessage).isVisible();
    }

    public void verifyCartAndCheckout() {
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        int productCount = addedProducts.size();
        for (int i=0;i<productCount;i++) {

            // Verify product name
            Locator productName = page.locator(".ActionCard-title a").nth(i);
            assertThat(productName).isVisible();
            String actualProductName = productName.textContent();
            assert actualProductName.contains(addedProducts.get(i).name) : "Product name mismatch: Expected " + addedProducts.get(i).name + " but got " + actualProductName;

            // Verify size
            Locator productSize = page.locator(".ActionCard-details div").nth(i);
            assertThat(productSize).isVisible();
            String actualSize = productSize.textContent();
            assert actualSize.contains(addedProducts.get(i).size) : "Product size mismatch: Expected " + addedProducts.get(i).size + " but got " + actualSize;

            // Verify price
            Locator productPrice = page.locator(".ActionCard-price span").nth(i);
            assertThat(productPrice).isVisible();
            String actualPriceText = productPrice.textContent();
            double actualPrice = extractPriceFromText(actualPriceText);
//            assert actualPrice == addedProducts.get(i).price : "Price mismatch: Expected " + addedProducts.get(i).price + " but got " + actualPrice;

            System.out.println("Product verified in cart: " + actualProductName + ", " + actualSize + ", $" + actualPrice);
        }

        double costBeforeVat = calculateCartTotal();
        double finalPrice = 0;
        double vatRate = 0.0725;

        if (page.locator("text='Discount (Kids first! 20% off)'").isVisible())
        {
            finalPrice = costBeforeVat - (costBeforeVat * 0.20); // 20% of price
        }
        else
        {
            finalPrice = costBeforeVat;
        }

//        double actualGrandTotal = extractPriceFromText(grandTotallbl.textContent());
//      assert String.valueOf(actualGrandTotal).equals(String.format("%.2f", finalPrice)) : "Price mismatch: Expected " + String.format("%.2f", finalPrice) + " but got " + actualGrandTotal;

        double vatAmount = finalPrice * vatRate;

        // Convert to string
        String vatStr = String.valueOf(vatAmount);

//        String trimmedVat = vatStr.substring(0, vatStr.indexOf(".") + 3);
//        double actualGrandTotalVat = extractPriceFromText(grandTotalVatlbl.textContent());

        checkOutBtn.click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

    }

    private double extractPriceFromText(String priceText) {
        return Double.parseDouble(priceText.replace("$", "").trim());
    }

}
