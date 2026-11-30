package servlet.share;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ReviewCreateDAO {

    public static void create(
        ReviewCreateRequest req,
        int reviewerId,
        Connection dbConnection
    ) {
        String sql = """
            INSERT INTO reviews
                (review_name, review_description, rating, recipe_id, reviewer_id)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps =
                 dbConnection.prepareStatement(sql)) {

            ps.setString(1, req.getName());
            ps.setString(2, req.getDescription());
            ps.setInt(3, req.getRating());
            ps.setInt(4, req.getRecipeId());
            ps.setInt(5, reviewerId);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                "Review creation failed: " + e.getMessage(),
                e
            );
        }
    }
}