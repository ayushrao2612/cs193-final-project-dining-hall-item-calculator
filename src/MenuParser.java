import java.util.ArrayList;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class MenuParser {

    public static ArrayList<MenuItemData> parseMenu(String menuJson) {

        ArrayList<MenuItemData> menuItems = new ArrayList<>();

        // Convert Purdue's JSON response into an object that Java can access.
        JsonObject menu =
                JsonParser.parseString(menuJson).getAsJsonObject();

        JsonArray meals = menu.getAsJsonArray("Meals");

        // Purdue organizes menu items by meal, station, and individual item.
        for (JsonElement mealElement : meals) {

            JsonObject meal = mealElement.getAsJsonObject();
            JsonArray stations = meal.getAsJsonArray("Stations");

            for (JsonElement stationElement : stations) {

                JsonObject station = stationElement.getAsJsonObject();
                JsonArray items = station.getAsJsonArray("Items");

                for (JsonElement itemElement : items) {

                    JsonObject item = itemElement.getAsJsonObject();

                    String name = item.get("Name").getAsString();
                    String id = item.get("ID").getAsString();

                    // This field indicates whether Purdue has nutrition data for the item.
                    boolean nutritionReady =
                            item.get("NutritionReady").getAsBoolean();

                    // Store the information needed to retrieve each item's nutrition.
                    menuItems.add(new MenuItemData(
                            name, id, nutritionReady));
                }
            }
        }

        return menuItems;
    }

    public static FoodItem parseNutrition(String nutritionJson) {

        // Convert the individual food's nutrition response into a JSON object.
        JsonObject nutritionData =
                JsonParser.parseString(nutritionJson).getAsJsonObject();

        String name = nutritionData.get("Name").getAsString();

        JsonArray nutrients =
                nutritionData.getAsJsonArray("Nutrition");

        // Start with -1 so missing nutrition values can be identified later.
        double calories = -1;
        double protein = -1;

        for (JsonElement nutrientElement : nutrients) {

            JsonObject nutrient = nutrientElement.getAsJsonObject();

            String nutrientName = nutrient.get("Name").getAsString();

            // Check that the calorie value exists before attempting to read it.
            if (nutrientName.equals("Calories")
                    && nutrient.has("Value")
                    && !nutrient.get("Value").isJsonNull()) {

                calories = nutrient.get("Value").getAsDouble();
            }

            // Retrieve protein separately because it is another filtering requirement.
            if (nutrientName.equals("Protein")
                    && nutrient.has("Value")
                    && !nutrient.get("Value").isJsonNull()) {

                protein = nutrient.get("Value").getAsDouble();
            }
        }

        // Exclude foods that do not have both values needed by the filter.
        if (calories == -1 || protein == -1) {
            return null;
        }

        return new FoodItem(name, calories, protein);
    }

    // Holds the menu information needed before retrieving detailed nutrition data.
    public static class MenuItemData {

        private String name;
        private String id;
        private boolean nutritionReady;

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
