package servlet.share;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.List;
import java.util.Set;

public class RecipeCreateDAO {
	private static final String recipes_sql = """
	    INSERT INTO recipes (
	        recipe_name,
	        recipe_description,
	        instructions,
	        total_minutes,
	        course,
	        ai_gen_description,
	        ai_gen_appliances,
	        ai_gen_cuisines,
	        ai_gen_dish_types,
	        ai_gen_total_minutes,
	        ai_gen_course,
	        ai_gen_ingredients,
	        author_id
	    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
	""";
	
	private static final String recipes_cook_ingredients_sql = """
        INSERT INTO recipes_cook_ingredients (
            recipe_id,
            ingredient_id,
            amount,
            amount_unit
        ) VALUES (?, ?, ?, ?)
    """;
	
	private static final String recipes_use_appliances_sql = """
		INSERT INTO recipes_use_appliances (
			recipe_id, 
			appliance_id
		) VALUES (?, ?)
	""";
	
    private static final String recipes_feature_cuisines_sql = """
    	INSERT INTO recipes_feature_cuisines (
    		recipe_id, 
    		cuisine_id
    	) VALUES (?, ?)
    """;
        
    private static final String recipes_has_dish_types_sql = """
    	INSERT INTO recipes_has_dish_types (
    		recipe_id, 
    		dish_type_id
    	) VALUES (?, ?)
    """;

	public static int create(RecipeCreateRequest requestInfo, int authorId, Connection dbConnection) {
        try {
            boolean previousAutoCommit = dbConnection.getAutoCommit();
            dbConnection.setAutoCommit(false);
            try {
            	int recipeId = insertRecipe(dbConnection, requestInfo, authorId);
                insertIngredients(dbConnection, recipeId, requestInfo.getIngredients());
                insertLinks(dbConnection, recipes_use_appliances_sql, recipeId, requestInfo.getApplianceIds());
                insertLinks(dbConnection, recipes_feature_cuisines_sql, recipeId, requestInfo.getCuisineIds());
                insertLinks(dbConnection, recipes_has_dish_types_sql, recipeId, requestInfo.getDishTypeIds());

                dbConnection.commit();
                return recipeId;
            } 
            catch (SQLException | RuntimeException e) {
                dbConnection.rollback();
                throw e;
            } 
            finally {
                dbConnection.setAutoCommit(previousAutoCommit);
            }
        } 
        catch (SQLException e) {
            throw new RuntimeException("Recipe creation failed: " + e.getMessage(), e);
        }
    }
	
	private static int insertRecipe(Connection dbConnection, RecipeCreateRequest requestInfo, int authorId) throws SQLException {
        String name = requestInfo.getName();
        String description = requestInfo.getDescription();
        String instructions = requestInfo.getInstructions();
        String course = requestInfo.getCourse();
        Integer minutes = requestInfo.getTotalMinutes();
        List<Integer> appliances = requestInfo.getApplianceIds();
        List<Integer> cuisines = requestInfo.getCuisineIds();
        List<Integer> dishTypes = requestInfo.getDishTypeIds();
        Set<String> aiFill = requestInfo.getAiFill();

        try (PreparedStatement ps = dbConnection.prepareStatement(recipes_sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setObject(2, description);
            ps.setString(3, instructions);
            ps.setObject(4, minutes);
            ps.setObject(5, course);
            ps.setBoolean(6, aiFill.contains("description") && description != null);
            ps.setBoolean(7, aiFill.contains("appliances") && !appliances.isEmpty());
            ps.setBoolean(8, aiFill.contains("cuisines") && !cuisines.isEmpty());
            ps.setBoolean(9, aiFill.contains("dishTypes") && !dishTypes.isEmpty());
            ps.setBoolean(10, aiFill.contains("totalMinutes") && minutes != null);
            ps.setBoolean(11, aiFill.contains("course") && course != null);
            ps.setBoolean(12, aiFill.contains("ingredients"));
            ps.setInt(13, authorId);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static void insertIngredients(Connection dbConnection, int recipeId, List<RecipeCreateRequest.IngredientLine> ingredients) throws SQLException {
        try (PreparedStatement ps = dbConnection.prepareStatement(recipes_cook_ingredients_sql)) {
            for (RecipeCreateRequest.IngredientLine line : ingredients) {
                ps.setInt(1, recipeId);
                ps.setInt(2, line.id);
                ps.setObject(3, line.amount);
                ps.setObject(4, line.unit);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertLinks(Connection dbConnection, String sql, int recipeId, List<Integer> ids) throws SQLException {
        if (ids.isEmpty()) return;
        try (PreparedStatement ps = dbConnection.prepareStatement(sql)) {
            for (Integer id : ids) {
                ps.setInt(1, recipeId);
                ps.setInt(2, id);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}