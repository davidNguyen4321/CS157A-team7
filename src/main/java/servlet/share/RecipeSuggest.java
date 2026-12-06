package servlet.share;

import database.DbAccess;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import servlet.security.ParamSecurity;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebServlet("/Recipes/Suggest")
public class RecipeSuggest extends HttpServlet {
    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        RecipeSuggestRequest requestInfo = new RecipeSuggestRequest(ParamSecurity.readRequestBody(request, 30000));

        response.getWriter().write(mapper.writeValueAsString(RecipeSuggestGemini.fill(requestInfo, DbAccess.getConnection())));
    }
}