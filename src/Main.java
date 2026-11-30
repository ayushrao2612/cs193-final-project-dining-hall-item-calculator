
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("================================");
        System.out.println("   PURDUE DINING FOOD FILTER");
        System.out.println("================================");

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
            System.out.println("Invalid dining hall selection.");
            scanner.close();
            return;
        }

        System.out.println("\nFetching " + location + " dining menu...");

        String menuJson = MenuFetcher.fetchMenu(
                location, LocalDate.now());

        if (menuJson == null) {
            System.out.println("Could not retrieve dining menu.");
            scanner.close();
            return;
        }

        ArrayList<MenuParser.MenuItemData> menuItems =
                MenuParser.parseMenu(menuJson);

        ArrayList<FoodItem> foods = new ArrayList<>();

        System.out.println("Found " + menuItems.size()
                + " menu items.");

        System.out.println("\nRetrieving nutrition information...");

        for (MenuParser.MenuItemData item : menuItems) {

            if (item.isNutritionReady()) {

                String nutritionJson =
                        MenuFetcher.fetchNutrition(item.getId());

                if (nutritionJson != null) {

                    FoodItem food =
                            MenuParser.parseNutrition(nutritionJson);

                    if (food != null) {
                        foods.add(food);
                    }
                }
            }
        }

        System.out.println("Successfully retrieved nutrition for "
                + foods.size() + " foods.");

        System.out.println("\nEnter your food requirements.");

        System.out.print("Maximum calories: ");
        double maxCalories = scanner.nextDouble();

        System.out.print("Minimum protein (grams): ");
        double minProtein = scanner.nextDouble();

        System.out.println("\nFOODS MATCHING YOUR REQUIREMENTS");
        System.out.println("================================");

        int matches = 0;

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
