package servlet.share;

import database.DbAccess;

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

        ReviewCreateDAO.create(requestInfo, sessionUserId, DbAccess.getConnection());

        response.getWriter().write("{}");
    }
}