package servlet.manage;

import auth.UserDAO;
import database.TableConfig;
import database.DbAccess;

import java.io.IOException;
import java.sql.Connection;
import java.util.Map;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import servlet.security.ParamSecurity;
import servlet.security.ServletParamException;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebServlet("/Manage/*")
public class Manage extends HttpServlet {
	private static final Map<String, TableConfig> CONFIGS = Map.of(
	    "/Ingredients", TableConfig.INGREDIENTS,
	    "/Appliances", TableConfig.APPLIANCES,
	    "/Cuisines", TableConfig.CUISINES,
	    "/DishTypes", TableConfig.DISH_TYPES,
	    "/DietaryRestrictions", TableConfig.DIETARY_RESTRICTIONS
	);

    private final ManageDAO manageDAO = new ManageDAO();
    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int sessionUserId = (Integer) request.getAttribute("userId");
        Connection dbConnection = DbAccess.getConnection();

        if (!UserDAO.isAdmin(sessionUserId, dbConnection)) {
            throw new ServletParamException(HttpServletResponse.SC_FORBIDDEN, "Non-admin attempted " + request.getPathInfo());
        }
        
        String path = request.getPathInfo() == null ? "" : request.getPathInfo();   // e.g. /Ingredients/Add
        int split = path.lastIndexOf('/');
        TableConfig config = split > 0 ? CONFIGS.get(path.substring(0, split)) : null;
        String action = split > 0 ? path.substring(split) : "";
        if (config == null) throw new ServletParamException(HttpServletResponse.SC_NOT_FOUND, "No manage config for " + path);

        ManageRequest req = new ManageRequest(ParamSecurity.readRequestBody(request, 5000));
        int count;
        switch (action) {
            case "/Add"    -> count = manageDAO.add(config, req.requireName(), req.getDescription(), dbConnection);
            case "/Delete" -> count = manageDAO.delete(config, req.requireIds(), dbConnection);
            default -> throw new ServletParamException(HttpServletResponse.SC_NOT_FOUND, "Unknown action " + action);
        }
        response.getWriter().write(mapper.writeValueAsString(Map.of("count", count)));
    }
}