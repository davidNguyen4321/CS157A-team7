package servlet.dropdown;

import java.util.Map;

import database.TableConfig;
import database.DbAccess;

import java.sql.Connection;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import servlet.security.ParamSecurity;
import servlet.security.ServletParamException;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebServlet("/Dropdown/*")
public class DropdownSearch extends HttpServlet {
	private static final Map<String, TableConfig> CONFIGS = Map.of(
        "/Appliances", TableConfig.APPLIANCES,
        "/Cuisines", TableConfig.CUISINES,
        "/Ingredients", TableConfig.INGREDIENTS,
        "/DishTypes", TableConfig.DISH_TYPES,
        "/Users", TableConfig.USERS,
        "/DietaryRestrictions", TableConfig.DIETARY_RESTRICTIONS
    );
	
	private final DropdownDAO dropdownDAO = new DropdownDAO();
	private static final ObjectMapper mapper = new ObjectMapper();
		
	@Override
	public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String pathInfo = request.getPathInfo();
        TableConfig config = (pathInfo == null) ? null : CONFIGS.get(pathInfo);

        if (config == null) throw new ServletParamException(HttpServletResponse.SC_NOT_FOUND, "Unknown dropdown");
		
		DropdownRequest dropdownRequest = new DropdownRequest(ParamSecurity.getParams(request, new String[] {"searchTerm", "excludeArray"}));
		Connection dbConnection = DbAccess.getConnection();
            
        try (PrintWriter pw = response.getWriter()) {
            pw.write(mapper.writeValueAsString(dropdownDAO.search(config, dropdownRequest, dbConnection)));
        }
    }
}