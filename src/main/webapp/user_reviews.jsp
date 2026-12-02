<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ page import="database.DbAccess" %>

<%@ page import="util.WebUtils" %>
<%@ page import="util.TimeFormatter" %>
<%@ page import="auth.UserDAO" %>

<%@ page import="java.sql.Connection" %>
<%@ page import="java.sql.PreparedStatement" %>
<%@ page import="java.sql.ResultSet" %>
<%@ page import="java.time.LocalDateTime" %>

<%@ page import="rendering.ReviewItem" %>
<%@ page import="rendering.ReviewListDAO" %>
<%@ page import="java.util.List" %>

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
	    List<ReviewItem> reviews = ReviewListDAO.findByReviewerId(profileId, null, con, sessionUserTimezone);
	
	    for (ReviewItem review : reviews) {
	        String recipeId = String.valueOf(review.recipeId);
	        String reviewImage = review.reviewImagePath;
	        String reviewDescription = review.description;
	        String recipeName = review.recipeName;
	        String formattedTime = review.timeAgo;
	%>

        	<a class="review-card-link"
			   href="${pageContext.request.contextPath}/recipe.jsp?recipeId=<%=recipeId%>">
			
			    <div class="full-review-card">
			
			        <% if (reviewImage != null && !reviewImage.trim().isEmpty()) { %>
			            <img class="full-review-image"
			                 src="${pageContext.request.contextPath}<%= WebUtils.esc(reviewImage) %>"
			                 alt="Review photo">
			        <% } %>
			
			        <h2 class="full-review-title">
			            <%= WebUtils.esc(recipeName) %>
			        </h2>
			
			        <p class="full-review-description">
			            <%= WebUtils.esc(reviewDescription) %>
			        </p>
			
			        <div class="full-review-footer">
			            <div class="card-rating">
			                <span class="stars"
			                      style="--rating: <%= review.rating %>;"
			                      aria-label="<%= review.rating %> out of 5 stars">
			                </span>
			                <span><%= review.rating %>/5</span>
			            </div>
			            <span class="review-date"><%= WebUtils.esc(formattedTime) %></span>
			        </div>
			
			    </div>

			</a>
        	<%
    }

    if (reviews.isEmpty()) {
%>

        <p>No reviews yet.</p>

<%
    }
%>

    </div>
</main>

</body>
</html>