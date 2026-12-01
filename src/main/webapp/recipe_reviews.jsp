<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ page import="database.DbAccess" %>
<%@ page import="java.sql.Connection" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.logging.Level" %>
<%@ page import="recipe.Recipe" %>
<%@ page import="recipe.RecipeDAO" %>
<%@ page import="recipe.ReviewItem" %>
<%@ page import="recipe.ReviewListDAO" %>
<%@ page import="util.Loggers" %>
<%@ page import="util.WebUtils" %>

<%@ include file="/WEB-INF/fragments/auth_check.jspf" %>

<%
    int recipeId;
    int sessionUserId = (Integer) session.getAttribute("userId");
    String sessionUserTimezone = (String) session.getAttribute("userTimezone");

    try {
        recipeId = Integer.parseInt(request.getParameter("recipeId"));
    } catch (Exception e) {
        response.sendError(400, "Invalid recipe ID.");
        return;
    }

    Recipe recipe;
    List<ReviewItem> reviews;

    try {
    	Connection dbConnection = DbAccess.getConnection();
        recipe = RecipeDAO.findById(recipeId, dbConnection, sessionUserId);
        if (recipe == null) {
            response.sendError(404, "Recipe not found.");
            return;
        }
        reviews = ReviewListDAO.findByRecipeId(recipeId, dbConnection, sessionUserTimezone);
    } catch (Exception e) {
        Loggers.OPERATION.log(Level.SEVERE, Loggers.describe(request) + " => Unable to load reviews for recipe " + recipeId, e);
        response.sendError(500, "Unable to load reviews.");
        return;
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= WebUtils.esc(recipe.name) %> Reviews | Recipe Genie</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/index.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/full_list.css">
</head>
<body>

<%@ include file="/WEB-INF/fragments/header.jspf" %>

<main class="full-list-page">
    <div class="full-list-header">
        <h1><%= WebUtils.esc(recipe.name) %> Reviews</h1>
        <a href="${pageContext.request.contextPath}/recipe.jsp?recipeId=<%= recipeId %>">
            Back to Recipe
        </a>
    </div>

    <% if (reviews.isEmpty()) { %>
        <p>No reviews yet.</p>
    <% } else { %>
        <div class="reviews-grid">
            <% for (ReviewItem review : reviews) { %>
                <a class="review-card-link"
                   href="${pageContext.request.contextPath}/profile.jsp?id=<%= review.reviewerId %>">
                    <div class="full-review-card">
                        <% if (review.reviewImagePath != null && !review.reviewImagePath.trim().isEmpty()) { %>
                            <img class="full-review-image"
                                 src="${pageContext.request.contextPath}<%= WebUtils.esc(review.reviewImagePath) %>"
                                 alt="Review photo">
                        <% } %>

                        <h2 class="full-review-title">
                            <%= WebUtils.esc(review.name != null && !review.name.isEmpty() ? review.name : "Review") %>
                        </h2>

                        <p class="full-review-description">
                            <%= WebUtils.esc(review.description != null ? review.description : "") %>
                        </p>

                        <div class="full-review-footer">
                            <div class="card-rating">
                                <span class="stars"
                                      style="--rating: <%= review.rating %>;"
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
</main>

</body>
</html>