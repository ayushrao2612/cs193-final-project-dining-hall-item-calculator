import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("================================");
        System.out.println("   PURDUE DINING FOOD FILTER");
        System.out.println("================================");

        // Let users choose a dining hall instead of always using Earhart.
        System.out.println("\nSELECT A DINING HALL");
        System.out.println("====================");
        System.out.println("1. Earhart");
        System.out.println("2. Ford");
        System.out.println("3. Hillenbrand");
        System.out.println("4. Wiley");
        System.out.println("5. Windsor");

        System.out.print("\nEnter your choice (1-5): ");
        int choice = scanner.nextInt();

        String location;

        // Convert the user's numerical selection into the API location name.
        if (choice == 1) {
            location = "Earhart";
        } else if (choice == 2) {
            location = "Ford";
        } else if (choice == 3) {
            location = "Hillenbrand";
        } else if (choice == 4) {
            location = "Wiley";
        } else if (choice == 5) {
            location = "Windsor";
        } else {
            // Stop before making an API request if the selection is invalid.
            System.out.println("Invalid dining hall selection.");
            scanner.close();
            return;
        }

        System.out.println("\nFetching " + location + " dining menu...");

        // Use today's date so the application retrieves the current menu.
        String menuJson = MenuFetcher.fetchMenu(
                location, LocalDate.now());

        if (menuJson == null) {
            System.out.println("Could not retrieve dining menu.");
            scanner.close();
            return;
        }

        // Convert the menu response into individual menu item objects.
        ArrayList<MenuParser.MenuItemData> menuItems =
                MenuParser.parseMenu(menuJson);

        ArrayList<FoodItem> foods = new ArrayList<>();

        System.out.println("Found " + menuItems.size()
                + " menu items.");

        System.out.println("\nRetrieving nutrition information...");

        // Only request nutrition data for items that have it available.
        for (MenuParser.MenuItemData item : menuItems) {

            if (item.isNutritionReady()) {

                String nutritionJson =
                        MenuFetcher.fetchNutrition(item.getId());

                if (nutritionJson != null) {

                    FoodItem food =
                            MenuParser.parseNutrition(nutritionJson);

                    // Exclude items when their required nutrition values are missing.
                    if (food != null) {
                        foods.add(food);
                    }
                }
            }
        }

        System.out.println("Successfully retrieved nutrition for "
                + foods.size() + " foods.");

        // Ask for requirements after retrieving the available food options.
        System.out.println("\nEnter your food requirements.");

        System.out.print("Maximum calories: ");
        double maxCalories = scanner.nextDouble();

        System.out.print("Minimum protein (grams): ");
        double minProtein = scanner.nextDouble();

        System.out.println("\nFOODS MATCHING YOUR REQUIREMENTS");
        System.out.println("================================");

        int matches = 0;

        // A food must satisfy both requirements to appear in the results.
        for (FoodItem food : foods) {

            if (food.getCalories() <= maxCalories
                    && food.getProtein() >= minProtein) {

                System.out.println("\n" + food.getName());
                System.out.println("Calories: "
                        + food.getCalories());
                System.out.println("Protein: "
                        + food.getProtein() + "g");

                matches++;
            }
        }

        if (matches == 0) {
            System.out.println("\nNo foods matched your requirements.");
        } else {
            System.out.println("\nFound " + matches
                    + " matching foods.");
        }

        scanner.close();
    }
}
