package servlet.share;

import database.DbAccess;
import rendering.RecipeDAO;
import servlet.security.ServletParamException;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import servlet.security.ParamSecurity;

@WebServlet("/Reviews/Create")
public class ReviewCreate extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int sessionUserId = (Integer) request.getAttribute("userId");
        
        ReviewCreateRequest requestInfo = new ReviewCreateRequest(ParamSecurity.readRequestBody(request, 5000));
        
        Integer authorId = RecipeDAO.findAuthorId(requestInfo.getRecipeId(), DbAccess.getConnection());
        if (authorId == null) throw new ServletParamException(HttpServletResponse.SC_NOT_FOUND, "recipe not found");
        if (authorId == sessionUserId) throw new ServletParamException(HttpServletResponse.SC_FORBIDDEN, "cannot review own recipe");

        ReviewCreateDAO.create(requestInfo, sessionUserId, DbAccess.getConnection());

        response.getWriter().write("{}");
    }
}