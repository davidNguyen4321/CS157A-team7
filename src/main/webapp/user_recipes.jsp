<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"%>

<%@ page import="util.WebUtils" %>
<%@ page import="auth.UserDAO" %>

<%@ include file="/WEB-INF/fragments/auth_check.jspf" %>
<%@ include file="/WEB-INF/fragments/auth_fetch.jspf" %>
<%@ include file="/WEB-INF/fragments/recipe_card_maker.jspf" %>

<%
    int profileId;

    try {
        profileId = Integer.parseInt(request.getParameter("id"));
    } catch (Exception e) {
        profileId = (Integer) session.getAttribute("userId");
    }

    int sessionUserId = (Integer) session.getAttribute("userId");

    UserDAO.User profile = UserDAO.findById(profileId);

    boolean available =
        profile != null && "Active".equals(profile.status);
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>
        <%= available
            ? WebUtils.esc(profile.name) + "'s Recipes"
            : "Recipes" %>
        | Recipe Genie
    </title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/index.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/full_list.css">
</head>

<body>

<%@ include file="/WEB-INF/fragments/header.jspf" %>

<main class="full-list-page">

<%
    if (!available) {
%>

    <h1>This profile is unavailable.</h1>

<%
    } else {
%>

    <div class="full-list-header">
        <h1>
            <%= WebUtils.esc(profile.name) %>'s Recipes
        </h1>

        <a href="${pageContext.request.contextPath}/profile.jsp?id=<%=profileId%>">
            Back to Profile
        </a>
    </div>

    <div id="allRecipesGrid" class="profile-grid"></div>

    <script>
        loadRecipeStrip(
            "allRecipesGrid",
            [<%=profileId%>],
            { "Publication Date": "descending" },
            <%=sessionUserId%>,
            { showUser: false },
            false
        ).then(function(recipes) {
            if (recipes.length === 0) {
                document.getElementById("allRecipesGrid").innerHTML =
                    "<p>No recipes yet.</p>";
            }
        });
    </script>

<%
    }
%>

</main>

</body>
</html>