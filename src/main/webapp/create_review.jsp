<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ page import="database.DbAccess" %>
<%@ page import="rendering.RecipeDAO" %>
<%@ page import="rendering.Recipe" %>
<%@ page import="util.WebUtils" %>

<%@ page import="java.sql.Connection" %>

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

    int sessionUserId =
        (Integer) session.getAttribute("userId");

    Connection dbConnection =
        DbAccess.getConnection();

    Recipe recipe =
        RecipeDAO.findById(
            recipeId,
            dbConnection,
            sessionUserId
        );

    if (recipe == null) {
        response.sendError(404, "Recipe not found.");
        return;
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
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/index.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/create_review.css">
</head>

<body>

<%@ include file="/WEB-INF/fragments/header.jspf" %>

<main class="review-form-page">

    <div class="review-form-card">

        <h1>
            Review <%= WebUtils.esc(recipe.name) %>
        </h1>

        <div id="errorMessage" class="review-error"></div>

        <form id="reviewForm">

            <label for="reviewName">
                Review title
            </label>

            <input type="text"
                   id="reviewName"
                   maxlength="100"
                   required>

            <label for="rating">
                Rating
            </label>

            <select id="rating" required>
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
                      maxlength="2000"
                      required></textarea>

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

<script>
    const reviewForm =
        document.getElementById("reviewForm");

    const errorMessage =
        document.getElementById("errorMessage");

    reviewForm.addEventListener("submit", async function(event) {
        event.preventDefault();

        errorMessage.style.display = "none";

        const requestBody = {
            recipeId: <%=recipeId%>,
            name: document.getElementById("reviewName").value,
            description: document.getElementById("reviewDescription").value,
            rating: Number(document.getElementById("rating").value)
        };

        try {
            const response = await authFetch(
                "${pageContext.request.contextPath}/Reviews/Create",
                {
                    method: "POST",
                    headers: {
                        "Content-Type":
                            "application/json; charset=UTF-8",
                        "Accept": "application/json"
                    },
                    body: JSON.stringify(requestBody)
                }
            );

            if (response.status === 409) {
                throw new Error("You've already reviewed this recipe.");
            }
            if (response.status === 403) {
                throw new Error("You can't review your own recipe.");
            }
            if (!response.ok) {
                throw new Error("Review could not be created.");
            }

            window.location.href =
                "${pageContext.request.contextPath}/recipe.jsp?recipeId=<%=recipeId%>";

        } catch (error) {
            errorMessage.textContent = error.message;
            errorMessage.style.display = "block";
        }
    });
</script>

</body>
</html>