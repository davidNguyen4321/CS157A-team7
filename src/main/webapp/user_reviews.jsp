<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ page import="database.DbAccess" %>

<%@ page import="util.WebUtils" %>
<%@ page import="util.TimeFormatter" %>
<%@ page import="auth.UserDAO" %>

<%@ page import="java.sql.Connection" %>
<%@ page import="java.sql.PreparedStatement" %>
<%@ page import="java.sql.ResultSet" %>
<%@ page import="java.time.LocalDateTime" %>

<%@ include file="/WEB-INF/fragments/auth_check.jspf" %>
<%@ include file="/WEB-INF/fragments/auth_fetch.jspf" %>
<%@ include file="/WEB-INF/fragments/review_card_maker.jspf" %>

<%
int profileId;
    try { profileId = Integer.parseInt(request.getParameter("id")); }
    catch (Exception e) { profileId = (Integer) session.getAttribute("userId"); }
    int sessionUserId = (Integer) session.getAttribute("userId");
    String sessionUserTimezone = (String) session.getAttribute("userTimezone");
    Connection con = DbAccess.getConnection();
    UserDAO.User profile = UserDAO.findById(profileId);
    boolean available = profile != null && "Active".equals(profile.status);
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>
        <%= WebUtils.esc(profile.name) %>'s Reviews | Recipe Genie
    </title>

    <link rel="stylesheet"
      href="${pageContext.request.contextPath}/css/index.css">
	
	<link rel="stylesheet"
	      href="${pageContext.request.contextPath}/css/full_list.css">

    <style>
        .full-list-page {
            max-width: 1200px;
            margin: 0 auto;
            padding: 32px;
        }

        .full-list-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 24px;
        }

        .reviews-grid {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 24px;
        }

        @media (max-width: 900px) {
            .reviews-grid {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }
        }

        @media (max-width: 600px) {
            .reviews-grid {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>

<body>

<%@ include file="/WEB-INF/fragments/header.jspf" %>

<main class="full-list-page">

    <div class="full-list-header">
        <h1>
            <%= WebUtils.esc(profile.name) %>'s Reviews
        </h1>

        <a href="profile.jsp?id=<%= profileId %>">
            Back to Profile
        </a>
    </div>

    <div id="allReviewsGrid" class="reviews-grid">

<%
    String reviewSql =
        "SELECT r.RECIPE_ID, " +
        "v.REVIEW_NAME, " +
        "v.REVIEW_DESCRIPTION, " +
        "v.RATING, " +
        "r.RECIPE_IMAGE_PATH, " +
        "v.REVIEW_ACTIVE_TIMESTAMP, " +
        "r.RECIPE_NAME, " +
        "v.REVIEW_IMAGE_PATH " +
        "FROM REVIEWS v " +
        "JOIN RECIPES r ON v.RECIPE_ID = r.RECIPE_ID " +
        "WHERE v.REVIEWER_ID = ? " +
        "AND v.REVIEW_STATUS = 'Active' " +
        "ORDER BY v.REVIEW_ACTIVE_TIMESTAMP DESC";

    boolean anyReview = false;

    try (PreparedStatement ps = con.prepareStatement(reviewSql)) {

        ps.setInt(1, profileId);

        try (ResultSet rs = ps.executeQuery()) {

        	while (rs.next()) {
        	    anyReview = true;
				
        	    String recipeId = rs.getString("RECIPE_ID");
        	    
        	    String recipeImage = rs.getString("RECIPE_IMAGE_PATH");

        	    if (recipeImage == null || recipeImage.isEmpty()) {
        	        recipeImage = "/images/recipes/recipe-placeholder.jpg";
        	    }

        	    String reviewImage = rs.getString("REVIEW_IMAGE_PATH");

        	    String reviewDescription =
        	        rs.getString("REVIEW_DESCRIPTION");

        	    String recipeName =
        	        rs.getString("RECIPE_NAME");

        	    String formattedTime =
        	        TimeFormatter.formatTimeAgo(
        	            rs.getObject(
        	                "REVIEW_ACTIVE_TIMESTAMP",
        	                LocalDateTime.class
        	            ),
        	            sessionUserTimezone
        	        );
        	%>

        	<a class="review-card-link"
			   href="${pageContext.request.contextPath}/recipe.jsp?recipeId=<%=recipeId%>">
			
			    <article class="full-review-card">
			
			        <img class="full-review-image"
			             src="${pageContext.request.contextPath}<%= WebUtils.esc(recipeImage) %>"
			             alt="Recipe image">
			
			        <h2 class="full-review-title">
			            <%= WebUtils.esc(recipeName) %>
			        </h2>
			
			        <div class="card-rating">
			            <span class="stars"
			                  style="--rating: <%= rs.getInt("RATING") %>;">
			            </span>
			
			            <%= rs.getInt("RATING") %>/5
			        </div>
			
			        <p class="full-review-description">
			            <%= WebUtils.esc(reviewDescription) %>
			        </p>
			
			        <div class="full-review-footer">
			            <span>Review</span>
			            <span><%= WebUtils.esc(formattedTime) %></span>
			        </div>
			
			    </article>

			</a>
        	<%
        	}
        }
    }

    if (!anyReview) {
%>

        <p>No reviews yet.</p>

<%
    }
%>

    </div>
</main>

</body>
</html>