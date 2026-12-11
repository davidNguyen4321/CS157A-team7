<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ page import="database.DbAccess" %>

<%@ page import="util.WebUtils" %>
<%@ page import="auth.UserDAO" %>

<%@ page import="java.sql.Connection" %>
<%@ page import="java.sql.PreparedStatement" %>
<%@ page import="java.sql.ResultSet" %>

<%@ page import="rendering.ReviewItem" %>
<%@ page import="rendering.ReviewListDAO" %>
<%@ page import="java.util.List" %>
<%@ page import="util.Loggers" %>
<%@ page import="java.util.logging.Level" %>

<%@ include file="/WEB-INF/fragments/auth_check.jspf" %>
<%@ include file="/WEB-INF/fragments/recipe_card_maker.jspf" %>
<%@ include file="/WEB-INF/fragments/review_card_maker.jspf" %>

<%
int profileId;
    try { profileId = Integer.parseInt(request.getParameter("id")); }
    catch (Exception e) { profileId = (Integer) session.getAttribute("userId"); }
    int sessionUserId = (Integer) session.getAttribute("userId");
    String sessionUserTimezone = (String) session.getAttribute("userTimezone");
    Connection con = DbAccess.getConnection();
    UserDAO.User profile;
    List<ReviewItem> profileReviews;
    try { 
    		profile = UserDAO.findById(profileId);
    		profileReviews = ReviewListDAO.findByReviewerId(profileId, 3, con, sessionUserTimezone);
    	}
    catch (Exception e) {
        Loggers.OPERATION.log(Level.SEVERE, Loggers.describe(request) + " => Unable to load profile " + profileId, e);
        response.sendError(500, "Unable to load profile.");
        return;
    }
    boolean available = profile != null && "Active".equals(profile.status);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%=available ? WebUtils.esc(profile.name) : "Profile"%> | Recipe Genie</title>
    <link rel="stylesheet" href="css/index.css">
    <link rel="stylesheet" href="css/auth.css">
</head>
<body>
<%@ include file="/WEB-INF/fragments/header.jspf" %>
<main class="profile-page">
<%
if (!available) {
%>
    <h1>This profile is unavailable.</h1>
<%
} else {
       String pic = WebUtils.or(profile.imagePath, "/images/users/user-placeholder.png");
%>
    <section class="profile-hero">
		<img class="profile-avatar" src="${pageContext.request.contextPath}<%= WebUtils.esc(pic) %>" alt="Avatar">
        <div id ="profile-container">
            <h1 style="margin:0;"><%=WebUtils.esc(profile.name)%></h1>
            <p class="profile-meta">Timezone: <%=WebUtils.esc(profile.timezone)%></p>
        </div>
    </section>

    <section class="profile-section">
        <h2>Biography</h2>
        <p><%=profile.description == null || profile.description.trim().isEmpty()
                ? "This user hasn't written a biography yet." : WebUtils.esc(profile.description)%></p>
    </section>

    <section class="profile-section">
        <div class="profile-section-head">
            <h2>Recipes</h2>
            <a class="see-all"
	            href="${pageContext.request.contextPath}/see_all.jsp?list=user-recipes&amp;id=<%=profileId%>">  
	            See all &rarr;
            </a>
        </div>
        <div id="recipeGrid" class="profile-grid">
      <script>      	
		function createNewFollow(self, followingId, userFollowed){
			self.classList.add("card-follow");
			self.setAttribute("onclick", "toggleFollow(this, " + followingId + ");");
			self.setAttribute("style", "cursor: pointer; border-radius: 0.5rem;");
			let followImage = document.createElement("img");
			followImage.classList.add("follow-icon");
			followImage.setAttribute('alt', "Follow icon");
			followImage.setAttribute('width', "16");
			followImage.setAttribute('height', "16");
			followImage.setAttribute('style', "vertical-align: middle; stroke: currentColor;");
			if(userFollowed){
				followImage.setAttribute('src', "${pageContext.request.contextPath}/images/following_icon.svg");
				self.textContent="Following";
				self.classList.add("active");
			}
			else{
				followImage.setAttribute('src', "${pageContext.request.contextPath}/images/follow_icon.svg");
				self.textContent="Follow";
			}
			self.append(followImage);
		}
		
	    let followTimeout = null;
		function toggleFollow(self, followingID){
			let url = "${pageContext.request.contextPath}/Toggle/Follow";
		    clearTimeout(followTimeout);
		    followTimeout = setTimeout(async function () { // to prevent the user from overloading the server with too many requests
				let response = await authFetch(url, {
		        	method:'POST',
		        	body: JSON.stringify({
		        		targetId: followingID
		        	}),
		        	headers:{
		                "Content-Type": "application/json; charset=UTF-8",
		                "Accept": "application/json; charset=UTF-8"
		        	}
		        });
				if (!response.ok) {
		        	throw new Error('Network response was not ok');
		        }
	        	let objects = await response.json(); // Creates a JSON object
	        	toggleFollowElement(self, objects["status"]);
		    }, 250);
		}
		
		function toggleFollowElement(self, toggleOnBoolean){
			let followImage = document.createElement("img");
			followImage.classList.add("follow-icon");
			followImage.setAttribute('alt', "Follow icon");
			followImage.setAttribute('width', "16");
			followImage.setAttribute('height', "16");
			followImage.setAttribute('style', "vertical-align: middle; stroke: currentColor; ");
			if(toggleOnBoolean){
				self.classList.add("active");
				followImage.setAttribute('src', "${pageContext.request.contextPath}/images/following_icon.svg");
				self.textContent="Following";
			}
			else{
				self.classList.remove("active");
				followImage.setAttribute('src', "${pageContext.request.contextPath}/images/follow_icon.svg");
				self.textContent="Follow";
			}
			self.append(followImage);
		}
		
	</script>
	<%
	if (profileId != sessionUserId) {
		String fsql = "SELECT 1 FROM follow " + 
			  		  "WHERE follower_id = ? " +
			  		  "AND following_id = ? ";
		try (PreparedStatement followStatement = con.prepareStatement(fsql)) {
			followStatement.setInt(1, sessionUserId);
			followStatement.setInt(2, profileId);
			try (ResultSet rs = followStatement.executeQuery()) {
				boolean isFollowing = rs.next();
	%>
		<script>
			let container = document.getElementById("profile-container");		
			let button = document.createElement("button");
      		createNewFollow(button, <%=profileId%>, <%=isFollowing%>);
      		container.append(button);
		</script>
	<%
			}
		}
	}
	%>
        <script>
        loadRecipeStrip(
            "recipeGrid",
            [<%=profileId%>],
            { "Publication Date": "descending" },
            <%=sessionUserId%>,
            { showUser: false },
            false, 3
        ).then(recipes => {
            if (recipes.length === 0) {
                document.getElementById("recipeGrid").innerHTML = "<p>No recipes yet.</p>";
            }
        });
        </script>
        </div>
    </section>

	<section class="profile-section">
        <div class="profile-section-head">
            <h2>Reviews</h2>
            <a class="see-all"
            	href="${pageContext.request.contextPath}/see_all.jsp?list=user-reviews&amp;id=<%=profileId%>">
            	See all &rarr;
            </a>
        </div>
        <div id="profileReviewsGrid" class="profile-grid"></div>
                <%
        if (profileReviews.isEmpty()) {
        %>
            <p>No reviews yet.</p>
        <%
        }
        for (ReviewItem review : profileReviews) {
        %>
            <script>
                addReviewCard(
                    "profileReviewsGrid",
                    <%=review.recipeId%>,
                    <%=WebUtils.escJS(review.recipeName)%>,
                    <%=WebUtils.escJS(review.description)%>,
                    <%=review.rating%>,
                    <%=WebUtils.escJS(review.reviewImagePath)%>,
                    <%=WebUtils.escJS(review.timeAgo)%>,
                    <%=profileId%>,
                    null,
                    null,
                    false,
                    "${pageContext.request.contextPath}"
                );
            </script>
        <%
        }
        %>
    </section>
<% } %>
</main>
</body>
</html>