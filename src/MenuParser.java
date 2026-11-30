
import java.util.ArrayList;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class MenuParser {

    public static ArrayList<MenuItemData> parseMenu(String menuJson) {

        ArrayList<MenuItemData> menuItems = new ArrayList<>();

        JsonObject menu =
                JsonParser.parseString(menuJson).getAsJsonObject();

        JsonArray meals = menu.getAsJsonArray("Meals");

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

                    boolean nutritionReady =
                            item.get("NutritionReady").getAsBoolean();

                    menuItems.add(new MenuItemData(
                            name, id, nutritionReady));
                }
            }
        }

        return menuItems;
    }

    public static FoodItem parseNutrition(String nutritionJson) {

        JsonObject nutritionData =
                JsonParser.parseString(nutritionJson).getAsJsonObject();

        String name = nutritionData.get("Name").getAsString();

        JsonArray nutrients =
                nutritionData.getAsJsonArray("Nutrition");

        double calories = -1;
        double protein = -1;

        for (JsonElement nutrientElement : nutrients) {

            JsonObject nutrient = nutrientElement.getAsJsonObject();

            String nutrientName = nutrient.get("Name").getAsString();

            if (nutrientName.equals("Calories")
                    && nutrient.has("Value")
                    && !nutrient.get("Value").isJsonNull()) {

                calories = nutrient.get("Value").getAsDouble();
            }

            if (nutrientName.equals("Protein")
                    && nutrient.has("Value")
                    && !nutrient.get("Value").isJsonNull()) {

                protein = nutrient.get("Value").getAsDouble();
            }
        }

        if (calories == -1 || protein == -1) {
            return null;
        }

        return new FoodItem(name, calories, protein);
    }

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
