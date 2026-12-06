package servlet.share;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ReviewCreateDAO {
	private static final String reviews_sql = """
        INSERT INTO reviews (
		    review_name, 
		    review_description, 
		    rating, 
		    recipe_id, 
		    reviewer_id
		) VALUES (?, ?, ?, ?, ?)
    """;

    public static void create(ReviewCreateRequest requestInfo, int reviewerId, Connection dbConnection) {
        try (PreparedStatement ps = dbConnection.prepareStatement(reviews_sql)) {
            ps.setString(1, requestInfo.getName());
            ps.setString(2, requestInfo.getDescription());
            ps.setInt(3, requestInfo.getRating());
            ps.setInt(4, requestInfo.getRecipeId());
            ps.setInt(5, reviewerId);

            ps.executeUpdate();
        } 
        catch (SQLException e) {
            throw new RuntimeException("Review creation failed: " + e.getMessage(), e);
        }
    }
}