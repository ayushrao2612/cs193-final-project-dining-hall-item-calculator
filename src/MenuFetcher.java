import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

public class MenuFetcher {

    // Base URL for the Purdue Dining Hall API
    private static final String API_URL = "https://api.hfs.purdue.edu/menus/v2/locations";
    // Base URL for the Purdue Dining Hall Nutrition API
    private static final String NUTRITION_API_URL = "https://api.hfs.purdue.edu/menus/v2/items/";
    // HttpClient instance for making HTTP requests
    private static final HttpClient client = HttpClient.newHttpClient();

    // Fetches the menu for a specific dining hall and date
    public static String fetchMenu(String location, LocalDate date) {

        try {
            // Encode the location to ensure it is URL-safe
            String encodedLocation = URLEncoder.encode(location, StandardCharsets.UTF_8).replace("+", "%20");

            String url = API_URL + "/" + encodedLocation + "/" + date;

            // Create an HTTP GET request to fetch the menu
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            // Send the request and get the response
            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return response.body();
            } else {
                System.out.println(
                        "Menu request failed. Status: "
                                + response.statusCode());
                return null;
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Menu request was interrupted.");
            return null;

        } catch (Exception e) {
            System.out.println("Error retrieving menu: " + e.getMessage());
            return null;
        }
    }

    public static String fetchNutrition(String itemId) {

        try {
            // Encode the item ID to ensure it is URL-safe
            String encodedItemId = URLEncoder.encode(itemId, StandardCharsets.UTF_8).replace("+", "%20");
            String url = NUTRITION_API_URL + encodedItemId;

            // Create an HTTP GET request to fetch the nutrition information
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            // Send the request and get the response
            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return response.body();
            } else {
                return null;
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;

        } catch (Exception e) {
            System.out.println(
                    "Error retrieving nutrition: " + e.getMessage());
            return null;
        }
    }
}
