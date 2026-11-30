<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ page import="database.DbAccess" %>
<%@ page import="recipe.RecipeDAO" %>
<%@ page import="recipe.Recipe" %>
<%@ page import="util.WebUtils" %>

<%@ page import="java.sql.Connection" %>
<%@ page import="java.sql.PreparedStatement" %>
<%@ page import="java.sql.SQLException" %>

<%@ include file="/WEB-INF/fragments/auth_check.jspf" %>
<%@ include file="/WEB-INF/fragments/auth_fetch.jspf" %>

<%
    int recipeId;

    try {
        recipeId = Integer.parseInt(request.getParameter("recipeId"));
    } catch (Exception e) {
        response.sendError(400, "Invalid recipe ID.");
        return;
    }

    int sessionUserId = (Integer) session.getAttribute("userId");

    Connection con = DbAccess.getConnection();

    Recipe recipe = RecipeDAO.findById(
        recipeId,
        con,
        sessionUserId
    );

    if (recipe == null) {
        response.sendError(404, "Recipe not found.");
        return;
    }

    String errorMessage = null;

    if ("POST".equalsIgnoreCase(request.getMethod())) {

        String reviewName =
            request.getParameter("reviewName");

        String reviewDescription =
            request.getParameter("reviewDescription");

        String ratingText =
            request.getParameter("rating");

        int rating = 0;

        try {
            rating = Integer.parseInt(ratingText);
        } catch (Exception e) {
            errorMessage = "Please choose a rating.";
        }

        if (errorMessage == null &&
            (reviewName == null ||
             reviewName.trim().isEmpty())) {

            errorMessage = "Please enter a review title.";
        }

        if (errorMessage == null &&
            (reviewDescription == null ||
             reviewDescription.trim().isEmpty())) {

            errorMessage = "Please enter a review.";
        }

        if (errorMessage == null &&
            (rating < 1 || rating > 5)) {

            errorMessage = "Rating must be between 1 and 5.";
        }

        if (errorMessage == null) {

            String insertSql =
                "INSERT INTO REVIEWS " +
                "(REVIEW_NAME, REVIEW_DESCRIPTION, RATING, " +
                "RECIPE_ID, REVIEWER_ID) " +
                "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement ps =
                     con.prepareStatement(insertSql)) {

                ps.setString(1, reviewName.trim());
                ps.setString(2, reviewDescription.trim());
                ps.setInt(3, rating);
                ps.setInt(4, recipeId);
                ps.setInt(5, sessionUserId);

                ps.executeUpdate();

                response.sendRedirect(
                    request.getContextPath()
                    + "/recipe.jsp?recipeId="
                    + recipeId
                );

                return;

            } catch (SQLException e) {

                if (e.getMessage() != null &&
                    e.getMessage().toLowerCase()
                        .contains("duplicate")) {

                    errorMessage =
                        "You have already reviewed this recipe.";
                } else {
                    errorMessage =
                        "Unable to create review.";
                }
            }
        }
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>
        Leave a Review | Recipe Genie
    </title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/index.css">

    <style>
        .review-form-page {
            max-width: 700px;
            margin: 3rem auto;
            padding: 2rem 1.5rem 4rem;
        }

        .review-form-card {
            background: #fffdf9;
            border: 1px solid #dccfbe;
            border-radius: 16px;
            padding: 2rem;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
        }

        .review-form-card h1 {
            margin-top: 0;
        }

        .review-form-card label {
            display: block;
            margin-top: 1.25rem;
            margin-bottom: 0.4rem;
            font-weight: 600;
        }

        .review-form-card input,
        .review-form-card select,
        .review-form-card textarea {
            width: 100%;
            box-sizing: border-box;
            padding: 0.8rem;
            border: 1px solid #cfc2b2;
            border-radius: 8px;
            font: inherit;
        }

        .review-form-card textarea {
            min-height: 160px;
            resize: vertical;
        }

        .review-form-buttons {
            display: flex;
            gap: 1rem;
            margin-top: 1.5rem;
        }

        .review-submit-button,
        .review-cancel-button {
            display: inline-block;
            padding: 0.8rem 1.2rem;
            border-radius: 6px;
            text-decoration: none;
            font-size: 1rem;
            cursor: pointer;
        }

        .review-submit-button {
            background: var(--accent);
            color: white;
            border: none;
        }

        .review-cancel-button {
            border: 1px solid var(--border);
            color: inherit;
            background: white;
        }

        .review-error {
            color: #b42318;
            background: #fef3f2;
            border: 1px solid #fecdca;
            padding: 0.8rem;
            border-radius: 8px;
            margin-bottom: 1rem;
        }
    </style>
</head>

<body>

<%@ include file="/WEB-INF/fragments/header.jspf" %>

<main class="review-form-page">

    <div class="review-form-card">

        <h1>
            Review <%= WebUtils.esc(recipe.name) %>
        </h1>

        <% if (errorMessage != null) { %>
            <div class="review-error">
                <%= WebUtils.esc(errorMessage) %>
            </div>
        <% } %>

        <form method="post"
              action="${pageContext.request.contextPath}/leave_review.jsp?recipeId=<%=recipeId%>">

            <label for="reviewName">
                Review title
            </label>

            <input type="text"
                   id="reviewName"
                   name="reviewName"
                   maxlength="100"
                   required
                   value="<%= request.getParameter("reviewName") == null
                        ? ""
                        : WebUtils.esc(request.getParameter("reviewName")) %>">

            <label for="rating">
                Rating
            </label>

            <select id="rating"
                    name="rating"
                    required>

                <option value="">Choose a rating</option>
                <option value="1">1/5</option>
                <option value="2">2/5</option>
                <option value="3">3/5</option>
                <option value="4">4/5</option>
                <option value="5">5/5</option>
            </select>

            <label for="reviewDescription">
                Review
            </label>

            <textarea id="reviewDescription"
                      name="reviewDescription"
                      maxlength="2000"
                      required><%= request.getParameter("reviewDescription") == null
                        ? ""
                        : WebUtils.esc(request.getParameter("reviewDescription")) %></textarea>

            <div class="review-form-buttons">

                <button class="review-submit-button"
                        type="submit">
                    Submit Review
                </button>

                <a class="review-cancel-button"
                   href="${pageContext.request.contextPath}/recipe.jsp?recipeId=<%=recipeId%>">
                    Cancel
                </a>

            </div>

        </form>

    </div>

</main>

</body>
</html>