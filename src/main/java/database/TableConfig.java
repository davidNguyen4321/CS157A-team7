package database;

public record TableConfig(String table, String idCol, String nameCol, String descCol, String imageCol, String activeCol) {
    public static final TableConfig INGREDIENTS = new TableConfig("ingredients", "ingredient_id", "ingredient_name", "ingredient_description", null, null);
    public static final TableConfig APPLIANCES = new TableConfig("appliances", "appliance_id", "appliance_name", "appliance_description", null, null);
    public static final TableConfig CUISINES = new TableConfig("cuisines", "cuisine_id", "cuisine_name", "cuisine_description", null, null);
    public static final TableConfig DISH_TYPES = new TableConfig("dish_types", "dish_type_id", "dish_type_name", "dish_type_description", null, null);
    public static final TableConfig DIETARY_RESTRICTIONS = new TableConfig("dietary_restrictions", "dietary_restriction_id", "dietary_restriction_name", "dietary_restriction_description", null, null);
    public static final TableConfig USERS = new TableConfig("users", "user_id", "user_name", "user_description", "user_image_path", "user_status");
}