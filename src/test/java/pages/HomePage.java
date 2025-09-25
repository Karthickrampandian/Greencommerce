package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;

public class HomePage {
    private final Page page;
    private final Locator menuLink;
    private final Locator menLink;
    private final Locator womenLink;

    public HomePage(Page page) {
        this.page = page;

        this.menuLink = page.locator("a.mui-style-bcaaky[href='/men/art']");
        this.menLink = page.locator("a.DesktopNavItem-root[href='/men']");
        this.womenLink = page.locator("a.DesktopNavItem-root[href='/women']");
    }

    public void navigateToLogin() {

        page.navigate("https://graphcommerce.vercel.app/");
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    public void navigateArtLink() {
        menuLink.click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    public void navigateMenLink() {
        menLink.click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    public void navigateWomenLink() {
        womenLink.click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }
}
