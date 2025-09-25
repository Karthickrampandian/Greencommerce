    package pages;

    import com.microsoft.playwright.Locator;
    import com.microsoft.playwright.Page;
    import com.microsoft.playwright.Response;
    import io.qameta.allure.Step;
    import utils.APIUtil;

    import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

    public class PaymentsPage {

        private final Page page;
        private final Locator firstnameTxt;
        private final Locator lastnameTxt;
        private final Locator phoneNumberTxt;
        private final Locator emailTxt;
        private final Locator streetTxt;
        private final Locator postalCodeTxt;
        private final Locator houseNumberTxt;
        private final Locator cityTxt;
        private final Locator countryTxt;
        private final Locator regionTxt;
        private final Locator pickUpStoreBtn;
        private final Locator nextbtn;
        private final Locator additionTxt;
        public PaymentsPage(Page page)
        {
            this.page = page;
            this.firstnameTxt = page.locator("input[name='firstname']");
            this.lastnameTxt = page.locator("input[name='lastname']");
            this.phoneNumberTxt = page.locator("input[name='telephone']");
            this.emailTxt = page.locator("input[name='email']");
            this.additionTxt = page.locator("input[name='addition']");
            this.streetTxt =  page.locator("input[name='street']");
            this.postalCodeTxt =  page.locator("input[name='postcode']");
            this.houseNumberTxt = page.locator("input[name='houseNumber']");
            this.cityTxt =  page.locator("input[name='city']");
            this.countryTxt = page.locator("input[name='countryCode']").locator("xpath=../div[@role='combobox']");
            this.regionTxt = page.locator("input[name='regionId']").locator("xpath=../div[@role='combobox']");
            this.pickUpStoreBtn=page.locator(".ActionCard-title:has-text('Flat Rate Fixed')");
            this.nextbtn = page.locator("[id='next']");
        }

        @Step("Fill in contact details and select Shipping")
        public void fillInDetails(String email, String firstname, String lastName, String street, String houseNumber, String postalCode,
                                  String city, String country,String region, String phoneNumber,String additionTxt)
        {
            setEmail(email);
            setFirstnameTxt(firstname);
            setLastnameTxt(lastName);
            setStreetTxt(street);
            setHouseNumberTxt(houseNumber);
            setAdditionTxt(additionTxt);
            setPostalCode(postalCode);
            setCityTxt(city);
            setCountryTxt(country);
            setRegionTxt(region);
            setPhoneNumber(phoneNumber);
            selectPickupAndProceed();
        }

        private void selectPickupAndProceed() {
            pickUpStoreBtn.waitFor();
            pickUpStoreBtn.click();
            Response response = page.waitForResponse(
                    resp -> resp.url().endsWith("/api/graphql") && resp.request().postData().contains("cart"),
                    () -> {
                        this.nextbtn.click();
                    }
            );
            String json = response.text();
            APIUtil api = new APIUtil();
            api.validateGuestEmail(json);
        }

        public void setFirstnameTxt(String firstnameTxt)
        {
            this.firstnameTxt.fill(firstnameTxt);
        }

        public void setAdditionTxt(String additionTxt){this.additionTxt.fill(additionTxt);}
        public void setLastnameTxt(String lastnameTxt)
        {
            this.lastnameTxt.fill(lastnameTxt);
        }

        public void setPhoneNumber(String phoneNumber)
        {
            this.phoneNumberTxt.fill(phoneNumber);
        }

        public void setPhoneNumberAndBlur(String phoneNumber)
        {
            this.phoneNumberTxt.fill(phoneNumber);
            this.phoneNumberTxt.blur();
        }

        public void setEmail(String email)
        {
            this.emailTxt.fill(email);
        }

        public void setEmailAndBlur(String email)
        {
            this.emailTxt.fill(email);
            this.emailTxt.blur();
        }

        public void setStreetTxt(String streetTxt)
        {
            this.streetTxt.fill(streetTxt);
        }

        public void setHouseNumberAndBlur(String streetTxt)
        {
            this.houseNumberTxt.fill(streetTxt);
            this.houseNumberTxt.blur();
        }

        public void setPostalCode(String postalCode)
        {
            this.postalCodeTxt.fill(postalCode);
        }

        public void setHouseNumberTxt(String houseNumberTxt)
        {
            this.houseNumberTxt.fill(houseNumberTxt);
        }

        public void setCountryTxt(String countryTxt)
        {
            this.countryTxt.click();

            Locator specificOption = page.locator("ul[role='listbox'] li", new Page.LocatorOptions().setHasText(countryTxt));
            assertThat(specificOption).isVisible();
            specificOption.click();
        }

        public void setRegionTxt(String regionTxt)
        {
            this.regionTxt.click();

            Locator specificOption = page.locator("ul[role='listbox'] li", new Page.LocatorOptions().setHasText(regionTxt));
            assertThat(specificOption).isVisible();
            specificOption.click();
        }
        public void setCityTxt(String cityTxt)
        {
            this.cityTxt.fill(cityTxt);
        }
        public void clickNextBtn()
        {
            this.nextbtn.click();
        }


        @Step("Verify alert message in payments page")
        public void verifyAlertMessage(String expectedAlertMessage) {
            Locator alertMessage = page.getByText(expectedAlertMessage);
            assertThat(alertMessage).isVisible();
        }

        @Step("Verify Error message in payments page")
        public void errorMessage(String fieldName)
        {
            Locator errorMsg = page.locator("//input[@name='"+fieldName+"']/ancestor::div[contains(@class,'MuiFormControl-root')]//p[contains(text(), 'This field is required')]");
            assertThat(errorMsg).isVisible();
        }

    }
