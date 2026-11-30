import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MenuFetcher {

    // Separate endpoints are used for menus and individual food nutrition data.
    private static final String API_URL =
            "https://api.hfs.purdue.edu/menus/v2/locations";

    private static final String NUTRITION_API_URL =
            "https://api.hfs.purdue.edu/menus/v2/items/";

    // Reuse one HTTP client for all requests instead of creating a new one each time.
    private static final HttpClient CLIENT =
            HttpClient.newHttpClient();

    public static String fetchMenu(String location, LocalDate date) {

        // Encode the location so names with spaces work correctly in the API URL.
        String encodedLocation = URLEncoder.encode(
                location, StandardCharsets.UTF_8
        ).replace("+", "%20");

        String url = API_URL + "/" + encodedLocation + "/" + date;

        // Request the menu as JSON because the parser processes JSON responses.
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = CLIENT.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            // Only return the response body when Purdue's API request succeeds.
            if (response.statusCode() != 200) {
                System.out.println("Failed to retrieve menu.");
                System.out.println("Status code: "
                        + response.statusCode());
                return null;
            }

            return response.body();

        } catch (Exception e) {
            // Return null so Main can stop processing when the API is unavailable.
            System.out.println("Could not connect to Purdue.");
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    public static String fetchNutrition(String itemId) {

        // Each menu item's ID identifies its individual nutrition endpoint.
        String url = NUTRITION_API_URL + itemId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = CLIENT.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            // Skip nutrition data when the API does not return a successful response.
            if (response.statusCode() != 200) {
                System.out.println("Failed to retrieve nutrition.");
                System.out.println("Status code: "
                        + response.statusCode());
                return null;
            }

            return response.body();

        } catch (Exception e) {
            System.out.println("Could not retrieve nutrition.");
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }
}
