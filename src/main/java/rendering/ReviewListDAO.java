package rendering;

import util.SqlBuilder;
import util.TimeFormatter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class ReviewListDAO {

	// Reviews about one recipe (no limit)
	public static List<ReviewItem> findByRecipeId(int recipeId, Connection dbConnection, String sessionUserTimezone) {
	    return findByRecipeId(recipeId, null, dbConnection, sessionUserTimezone); // no limit
	}

	// Reviews about one recipe (recipe page)
	public static List<ReviewItem> findByRecipeId(int recipeId, Integer limit, Connection dbConnection, String sessionUserTimezone) {
		return find("recipe_id = ?", recipeId, limit, dbConnection, sessionUserTimezone);
	}

	// Reviews written by one user (profile page)
	public static List<ReviewItem> findByReviewerId(int reviewerId, Integer limit, Connection dbConnection, String sessionUserTimezone) {
		return find("reviewer_id = ?", reviewerId, limit, dbConnection, sessionUserTimezone);
	}
	
	// Reviews about recipes authored by one user (home page "Reviews for You")
	public static List<ReviewItem> findByRecipeAuthorId(int authorId, Integer limit, Connection dbConnection, String sessionUserTimezone) {
		return find("author_id = ?", authorId, limit, dbConnection, sessionUserTimezone);
	}
	
	public static List<ReviewItem> find(String condition, int id, Integer limit, Connection dbConnection, String sessionUserTimezone) {
		SqlBuilder sb = new SqlBuilder();
        
        sb.addString("SELECT recipe_id, recipe_name, reviewer_id, review_name, review_description, rating, review_active_timestamp, review_image_path, user_name, user_image_path ")
          .addString("FROM reviews NATURAL JOIN recipes NATURAL LEFT JOIN (SELECT user_id AS reviewer_id, user_name, user_image_path FROM users) reviewers ")
		  .addString("WHERE review_status = 'Active' AND " + condition + " ").addParam(id);
        sb.addString("ORDER BY review_active_timestamp DESC ");
        if (limit != null) sb.addString("LIMIT ?").addParam(limit);

        try (PreparedStatement ps = sb.build(dbConnection);
   		     ResultSet rs = ps.executeQuery()) {

   			List<ReviewItem> reviews = new ArrayList<>();
   			while (rs.next()) {
   				ReviewItem review = new ReviewItem();
   				review.recipeId = rs.getInt("recipe_id");
   				review.recipeName = rs.getString("recipe_name");
   				review.reviewerId = rs.getInt("reviewer_id");
   				review.name = rs.getString("review_name");
   				review.description = rs.getString("review_description");
   				review.rating = rs.getInt("rating");
   				review.timeAgo = TimeFormatter.formatTimeAgo(rs.getObject("review_active_timestamp", LocalDateTime.class), sessionUserTimezone);
   				review.reviewImagePath = rs.getString("review_image_path");
   				review.reviewerName = rs.getString("user_name");
   				review.reviewerImagePath = rs.getString("user_image_path");
   				reviews.add(review);
   			}
   			return reviews;
   		}
   		catch (SQLException e) {
   			throw new RuntimeException("Reviews load failed: " + e.getMessage(), e);
   		}
    }
}