package servlet.manage;

import auth.UserDAO;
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
	private static final Map<String, ManageConfig> CONFIGS = Map.of(
	    "/Ingredients", new ManageConfig("ingredients", "ingredient_id", "ingredient_name", "ingredient_description",
	        "ingredient_image_path", "/images/ingredients/tomato.jpg"),
	    "/Appliances", new ManageConfig("appliances", "appliance_id", "appliance_name", "appliance_description",
	        "appliance_image_path", "/images/appliances/oven.jpg"),
	    "/Cuisines", new ManageConfig("cuisines", "cuisine_id", "cuisine_name", "cuisine_description", null, null),
	    "/DishTypes", new ManageConfig("dish_types", "dish_type_id", "dish_type_name", "dish_type_description", null, null),
	    "/DietaryRestrictions", new ManageConfig("dietary_restrictions", "dietary_restriction_id",
	    	    "dietary_restriction_name", "dietary_restriction_description", null, null)
	);

    private final ManageDAO dao = new ManageDAO();
    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int sessionUserId = (Integer) request.getAttribute("userId");
        Connection db = DbAccess.getConnection();

        if (!UserDAO.isAdmin(sessionUserId, db))   // checked on every single operation
            throw new ServletParamException(HttpServletResponse.SC_FORBIDDEN, "Non-admin attempted " + request.getPathInfo());

        String path = request.getPathInfo() == null ? "" : request.getPathInfo();   // e.g. /Ingredients/Add
        int split = path.lastIndexOf('/');
        ManageConfig config = split > 0 ? CONFIGS.get(path.substring(0, split)) : null;
        String action = split > 0 ? path.substring(split) : "";
        if (config == null) throw new ServletParamException(HttpServletResponse.SC_NOT_FOUND, "No manage config for " + path);

        ManageRequest req = new ManageRequest(ParamSecurity.readRequestBody(request, 5000));
        int count;
        switch (action) {
            case "/Add"    -> count = dao.add(config, req.requireName(), req.getDescription(), db);
            case "/Delete" -> count = dao.delete(config, req.requireIds(), db);
            default -> throw new ServletParamException(HttpServletResponse.SC_NOT_FOUND, "Unknown action " + action);
        }
        response.getWriter().write(mapper.writeValueAsString(Map.of("count", count)));
    }
}