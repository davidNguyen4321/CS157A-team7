<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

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

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/index.css">

    <style>
        .review-form-page {
            max-width: 700px;
            margin: 2rem auto;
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
            padding: 0.8rem 1.2rem;
            border-radius: 6px;
            font-size: 1rem;
            cursor: pointer;
        }

        .review-submit-button {
            background: var(--accent);
            color: white;
            border: none;
        }

        .review-cancel-button {
            color: inherit;
            background: white;
            border: 1px solid var(--border);
            text-decoration: none;
        }

        .review-error {
            display: none;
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