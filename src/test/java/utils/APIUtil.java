package utils;

import org.json.JSONObject;

public class APIUtil {

    public void validateGuestEmail(String jsonResponse) {
        // Parse the JSON string into a JSONObject
        JSONObject responseJson = new JSONObject(jsonResponse);

        // Navigate the JSON path to get the cart data
        JSONObject cartData = responseJson.getJSONObject("data")
                .getJSONObject("setGuestEmailOnCart")
                .getJSONObject("cart");

        String actualId = cartData.getString("id");
        String actualEmail = cartData.getString("email");

        String expectedEmail ="Test@email.com";

        // Validation 1: Check if the cart ID is present and not empty
        if (actualId != null && !actualId.trim().isEmpty()) {
            System.out.println("Cart ID found. ID: " + actualId);
        } else {
            System.err.println("Cart ID is null or empty.");
        }

        // Validation 2: Check if the email matches the expected value
        if (actualEmail.equals(expectedEmail)) {
            System.out.println("Email matches. Expected: " + expectedEmail + ", Found: " + actualEmail);
        } else {
            System.err.println("Email mismatch. Expected: " + expectedEmail + ", Found: " + actualEmail);
        }
    }

}
