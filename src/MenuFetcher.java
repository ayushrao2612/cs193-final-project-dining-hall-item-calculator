
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MenuFetcher {

    private static final String API_URL =
            "https://api.hfs.purdue.edu/menus/v2/locations";

    private static final String NUTRITION_API_URL =
            "https://api.hfs.purdue.edu/menus/v2/items/";

    private static final HttpClient CLIENT =
            HttpClient.newHttpClient();

    public static String fetchMenu(String location, LocalDate date) {

        String encodedLocation = URLEncoder.encode(
                location, StandardCharsets.UTF_8
        ).replace("+", "%20");

        String url = API_URL + "/" + encodedLocation + "/" + date;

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

            if (response.statusCode() != 200) {
                System.out.println("Failed to retrieve menu.");
                System.out.println("Status code: "
                        + response.statusCode());
                return null;
            }

            return response.body();

        } catch (Exception e) {
            System.out.println("Could not connect to Purdue.");
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    public static String fetchNutrition(String itemId) {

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
