package servlet.share;

import database.DbAccess;

import java.io.IOException;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import servlet.security.ParamSecurity;

@WebServlet("/Reviews/Create")
public class ReviewCreate extends HttpServlet {

    private static final ObjectMapper mapper =
        new ObjectMapper();

    @Override
    protected void doPost(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {

    	Object userIdAttribute =
    		  request.getAttribute("userId");

    	if (!(userIdAttribute instanceof Integer)) {
    		   userIdAttribute =
    		   request.getSession().getAttribute("userId");
    		}

    		if (!(userIdAttribute instanceof Integer)) {
    		    response.sendError(
    		        HttpServletResponse.SC_UNAUTHORIZED,
    		        "You must be logged in."
    		    );
    		    return;
    		}

    		int sessionUserId =
    		    (Integer) userIdAttribute;

        ReviewCreateRequest requestInfo =
            new ReviewCreateRequest(
                ParamSecurity.readRequestBody(request, 5000)
            );

        ReviewCreateDAO.create(
            requestInfo,
            sessionUserId,
            DbAccess.getConnection()
        );

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
            mapper.writeValueAsString(
                Map.of("recipeId", requestInfo.getRecipeId())
            )
        );
    }
}