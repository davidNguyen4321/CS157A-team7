<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ page import="database.DbAccess" %>
<%@ page import="auth.UserDAO" %>
<%@ page import="rendering.FollowDAO" %>
<%@ page import="rendering.Recipe" %>
<%@ page import="rendering.RecipeDAO" %>
<%@ page import="rendering.ReviewItem" %>
<%@ page import="rendering.ReviewListDAO" %>
<%@ page import="util.WebUtils" %>
<%@ page import="java.sql.Connection" %>
<%@ page import="java.util.List" %>

<%@ include file="/WEB-INF/fragments/auth_check.jspf" %>
<%@ include file="/WEB-INF/fragments/auth_fetch.jspf" %>
<%@ include file="/WEB-INF/fragments/recipe_card_maker.jspf" %>

<%
    int sessionUserId = (Integer) session.getAttribute("userId");
    String sessionUserTimezone = (String) session.getAttribute("userTimezone");
    String ctx = request.getContextPath();
    Connection dbConnection = DbAccess.getConnection();

    String list = request.getParameter("list");
    if (list == null) list = "";

    Integer idParam = null;
    try { idParam = Integer.parseInt(request.getParameter("id")); } catch (Exception e) { }
    int id = idParam != null ? idParam : sessionUserId;

    String title = "";
    String backUrl = ctx + "/index.jsp?tab=discover";
    String backLabel = "Back to Home";

    boolean showReviews = false;          // true: review cards, false: recipe cards (loaded by JS)
    boolean reviewsLinkToRecipe = true;   // false: each review links to its reviewer's profile
    List<ReviewItem> reviews = null;

    String authorIdsJs = "[]";
    String sortJs = "{ \"Publication Date\": \"descending\" }";
    boolean rank = false;
    boolean showUser = false;
    boolean skipRecipeLoad = false;
    String emptyText = "No recipes yet.";

    switch (list) {
        case "user-recipes":
        case "user-reviews": {
            UserDAO.User profile = UserDAO.findById(id);
            if (profile == null || !"Active".equals(profile.status)) {
                response.sendError(404, "This profile is unavailable.");
                return;
            }
            backUrl = ctx + "/profile.jsp?id=" + id;
            backLabel = "Back to Profile";
            if (list.equals("user-recipes")) {
                title = profile.name + "'s Recipes";
                authorIdsJs = "[" + id + "]";
            } else {
                title = profile.name + "'s Reviews";
                showReviews = true;
                reviews = ReviewListDAO.findByReviewerId(id, null, dbConnection, sessionUserTimezone);
            }
            break;
        }
        case "recipe-reviews": {
            if (idParam == null) { response.sendError(400, "Invalid recipe ID."); return; }
            Recipe recipe = RecipeDAO.findById(id, dbConnection, sessionUserId);
            if (recipe == null) { response.sendError(404, "Recipe not found."); return; }
            title = recipe.name + " Reviews";
            backUrl = ctx + "/recipe.jsp?recipeId=" + id;
            backLabel = "Back to Recipe";
            showReviews = true;
            reviewsLinkToRecipe = false;
            reviews = ReviewListDAO.findByRecipeId(id, null, dbConnection, sessionUserTimezone);
            break;
        }
        case "feed": {
            List<Integer> followedIds = FollowDAO.findFollowingIds(sessionUserId, dbConnection);
            title = "Your Feed";
            authorIdsJs = followedIds.toString();
            showUser = true;
            if (followedIds.isEmpty()) {
                skipRecipeLoad = true;
                emptyText = "You're not following anyone yet.";
            }
            break;
        }
        case "popular":
            title = "Your Most Popular";
            authorIdsJs = "[" + sessionUserId + "]";
            sortJs = "{ \"Bookmarks\": \"descending\", \"Publication Date\": \"descending\" }";
            rank = true;
            break;
        case "reviews-for-you":
            title = "Reviews for You";
            showReviews = true;
            reviews = ReviewListDAO.findByRecipeAuthorId(sessionUserId, null, dbConnection, sessionUserTimezone);
            break;
        default:
            response.sendError(400, "Unknown list.");
            return;
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= WebUtils.esc(title) %> | Recipe Genie</title>
    <link rel="stylesheet" href="<%= ctx %>/css/index.css">
    <link rel="stylesheet" href="<%= ctx %>/css/full_list.css">
</head>
<body>

<%@ include file="/WEB-INF/fragments/header.jspf" %>

<main class="full-list-page">

    <div class="full-list-header">
        <h1><%= WebUtils.esc(title) %></h1>
        <a class="back-link" href="<%= backUrl %>"><%= backLabel %>
        	<span class="back-arrow" aria-hidden="true">&rarr;</span>
        </a>
    </div>

<% if (showReviews) { %>
    <% if (reviews.isEmpty()) { %>
        <p>No reviews yet.</p>
    <% } else { %>
        <div class="reviews-grid">
        <% for (ReviewItem review : reviews) {
               String href = reviewsLinkToRecipe
                   ? ctx + "/recipe.jsp?recipeId=" + review.recipeId
                   : ctx + "/profile.jsp?id=" + review.reviewerId;
               String cardTitle = reviewsLinkToRecipe
                   ? review.recipeName
                   : (review.name != null && !review.name.isEmpty() ? review.name : "Review");
        %>
            <a class="review-card-link" href="<%= href %>">
                <div class="full-review-card">
                    <% if (review.reviewImagePath != null && !review.reviewImagePath.trim().isEmpty()) { %>
                        <img class="full-review-image" src="<%= ctx %><%= WebUtils.esc(review.reviewImagePath) %>" alt="Review photo">
                    <% } %>
                    <h2 class="full-review-title"><%= WebUtils.esc(cardTitle) %></h2>
                    <p class="full-review-description"><%= WebUtils.esc(review.description != null ? review.description : "") %></p>
                    <div class="full-review-footer" style="justify-content: left; align-items: center;">
                    	<% if (review.reviewerImagePath != null && !review.reviewerImagePath.trim().isEmpty()) { %>
                    		<img class="mini-pic" src="<%= ctx %><%= WebUtils.esc(review.reviewerImagePath) %>" alt="Author photo">
                    	<% } else { %>
                    		<img class="mini-pic" src="<%= ctx %>/images/users/user-placeholder.png" alt="Author photo">
						<% } %>
                    	<% if (WebUtils.esc(review.reviewerName) != null && !WebUtils.esc(review.reviewerName).trim().isEmpty()) { %>
							<span class="author-name"><%=WebUtils.esc(review.reviewerName)%></span>
                    	<% } else { %>
                    		<span class="author-name">Anonymous</span>
                    	<% } %>
                    </div>
                    <div class="full-review-footer" style="border-top: 0px;">
                        <div class="card-rating">
                            <span class="stars" style="--rating: <%= review.rating %>;"
                                  aria-label="<%= review.rating %> out of 5 stars"></span>
                            <span><%= review.rating %>/5</span>
                        </div>
                        <span class="review-date"><%= WebUtils.esc(review.timeAgo) %></span>
                    </div>
                </div>
            </a>
        <% } %>
        </div>
    <% } %>
<% } else { %>
    <div id="allRecipesGrid" class="profile-grid"></div>
    <% if (skipRecipeLoad) { %>
        <p><%= WebUtils.esc(emptyText) %></p>
    <% } else { %>
        <script>
            loadRecipeStrip(
                "allRecipesGrid",
                <%= authorIdsJs %>,
                <%= sortJs %>,
                <%= sessionUserId %>,
                { showUser: <%= showUser %>, rank: <%= rank %> },
                false
            ).then(function(recipes) {
            	if (recipes.length === 0) {
            	    const p = document.createElement("p");
            	    p.textContent = <%= WebUtils.escJS(emptyText) %>;
            	    document.getElementById("allRecipesGrid").appendChild(p);
            	}
            });
        </script>
    <% } %>
<% } %>

</main>
</body>
</html>