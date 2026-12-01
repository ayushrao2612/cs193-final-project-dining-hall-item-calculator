import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        //create a scanner to read user input
        Scanner scanner = new Scanner(System.in);

        // Display the welcome message and dining hall options
        System.out.println("==================================");
        System.out.println(" Purdue Dining Hall Food Finder");
        System.out.println("==================================");

        System.out.println("Select a dining hall:");
        System.out.println("1. Earhart");
        System.out.println("2. Ford");
        System.out.println("3. Hillenbrand");
        System.out.println("4. Wiley");
        System.out.println("5. Windsor");

        System.out.print("Enter your choice: ");

        int choice;

        //user response
        try {
            choice = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice.");
            scanner.close();
            return;
        }

        String location;

        switch (choice) {
            case 1:
                location = "Earhart";
                break;
            case 2:
                location = "Ford";
                break;
            case 3:
                location = "Hillenbrand";
                break;
            case 4:
                location = "Wiley";
                break;
            case 5:
                location = "Windsor";
                break;
            default:
                System.out.println("Invalid dining hall selection.");
                scanner.close();
                return;
        }

        System.out.print("Enter your maximum calories: ");

        double maxCalories;

        try {
            maxCalories = Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            scanner.close();
            return;
        }

        System.out.print("Enter your minimum protein (grams): ");

        double minProtein;

        try {
            minProtein = Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            scanner.close();
            return;
        }

        System.out.println();
        System.out.println("Fetching menu for " + location + "...");

        // Fetch the menu for the selected dining hall and date
        String menuJson = MenuFetcher.fetchMenu(location, LocalDate.now());

        if (menuJson == null) {
            System.out.println("Could not retrieve the dining hall menu.");
            scanner.close();
            return;
        }
        // Parse the menu JSON to extract menu items
        ArrayList<MenuParser.MenuItemData> menuItems = MenuParser.parseMenu(menuJson);

        if (menuItems.isEmpty()) {
            System.out.println("No menu items were found.");
            scanner.close();
            return;
        }

        System.out.println("Found " + menuItems.size() + " menu items.");
        System.out.println("Checking nutrition information...");

        // Filter the menu items based on user-defined nutrition criteria
        ArrayList<FoodItem> matchingFoods = new ArrayList<>();

        for (MenuParser.MenuItemData menuItem : menuItems) {

            if (!menuItem.isNutritionReady()) {
                continue;
            }

            String nutritionJson = MenuFetcher.fetchNutrition(menuItem.getId());

            if (nutritionJson == null) {
                continue;
            }

            FoodItem food = MenuParser.parseNutrition(nutritionJson, menuItem.getName());

            if (food == null) {
                continue;
            }

            if (food.getCalories() <= maxCalories
                && food.getProtein() >= minProtein) {
                matchingFoods.add(food);
            }
        }

        // Display the matching foods to the user
        System.out.println();
        System.out.println("==================================");
        System.out.println(" Matching Foods at " + location);
        System.out.println("==================================");

        if (matchingFoods.isEmpty()) {
            System.out.println("No foods matched your nutrition filters.");
        } else {
            for (FoodItem food : matchingFoods) {
                System.out.println();
                System.out.println("Food: " + food.getName());
                System.out.println("Calories: " + food.getCalories());
                System.out.println("Protein: " + food.getProtein() + "g");
            }

            System.out.println();
            System.out.println("Total matching foods: " + matchingFoods.size());
        }

        scanner.close();
    }
}
