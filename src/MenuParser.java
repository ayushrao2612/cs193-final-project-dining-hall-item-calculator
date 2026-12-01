import java.util.ArrayList;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class MenuParser {

    public static ArrayList<MenuItemData> parseMenu(String menuJson) {

        // Create an ArrayList to hold the parsed menu items
        ArrayList<MenuItemData> menuItems = new ArrayList<>();

        try {
            // Parse the JSON string into a JsonObject
            JsonObject root = JsonParser.parseString(menuJson).getAsJsonObject();
            // Get the "Meals" array from the root object
            JsonArray meals = root.getAsJsonArray("Meals");


            // Iterate through each meal in the "Meals" array
            for (JsonElement mealElement : meals) {

                JsonObject meal = mealElement.getAsJsonObject();
                JsonArray stations = meal.getAsJsonArray("Stations");

                // Iterate through each station in the "Stations" array
                for (JsonElement stationElement : stations) {

                    JsonObject station = stationElement.getAsJsonObject();
                    JsonArray items = station.getAsJsonArray("Items");

                    // Iterate through each item in the "Items" array
                    for (JsonElement itemElement : items) {

                        // Get the item object and extract its properties
                        JsonObject item = itemElement.getAsJsonObject();

                        String name = item.get("Name").getAsString();
                        String id = item.get("ID").getAsString();

                        // Check if the item has nutrition information available
                        boolean nutritionReady = item.get("NutritionReady").getAsBoolean();

                        menuItems.add(new MenuItemData(name, id, nutritionReady));
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error parsing menu: " + e.getMessage());
        }

        return menuItems;
    }

    public static FoodItem parseNutrition(String nutritionJson, String name) {

        try {

            // Parse the nutrition JSON to extract calories and protein information
            JsonObject root = JsonParser.parseString(nutritionJson).getAsJsonObject();

            // Get the "Nutrition" array from the root object
            JsonArray nutrition = root.getAsJsonArray("Nutrition");

            // Initialize variables to hold calories and protein values
            double calories = -1;
            double protein = -1;

            // Iterate through each nutrient in the "Nutrition" array
            for (JsonElement nutritionElement : nutrition) {

                JsonObject nutrient = nutritionElement.getAsJsonObject();

                // Check if the nutrient has valid "Name" and "Value" properties
                if (nutrient.get("Name") == null
                    || nutrient.get("Value") == null
                    || nutrient.get("Value").isJsonNull()) {
                    continue;
                    }

                // Extract the nutrient name and value
                String nutrientName = nutrient.get("Name").getAsString();
                double value = nutrient.get("Value").getAsDouble();

                if (nutrientName.equalsIgnoreCase("Calories")) {
                    calories = value;
                }

                if (nutrientName.equalsIgnoreCase("Protein")) {
                    protein = value;
                }
            }

            if (calories < 0 || protein < 0) {
                return null;
            }

            return new FoodItem(name, calories, protein);

        } catch (Exception e) {
            System.out.println(
                    "Error parsing nutrition for " + name
                            + ": " + e.getMessage());
            return null;
        }
    }

    // Inner class to hold menu item data
    public static class MenuItemData {

        private final String name;
        private final String id;
        private final boolean nutritionReady;

        public MenuItemData(String name, String id, boolean nutritionReady) {
            this.name = name;
            this.id = id;
            this.nutritionReady = nutritionReady;
        }

        public String getName() {
            return name;
        }

        public String getId() {
            return id;
        }

        public boolean isNutritionReady() {
            return nutritionReady;
        }
    }
}
