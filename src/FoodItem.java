public class FoodItem {

    private String name;
    private double calories;
    private double protein;

    // Store the food's name and nutrition values in one object.
    public FoodItem(String name, double calories, double protein) {
        this.name = name;
        this.calories = calories;
        this.protein = protein;
    }

    // Return the food's name for displaying matching results.
    public String getName() {
        return name;
    }

    // Return calories so Main can check the maximum calorie requirement.
    public double getCalories() {
        return calories;
    }

    // Return protein so Main can check the minimum protein requirement.
    public double getProtein() {
        return protein;
    }
}
