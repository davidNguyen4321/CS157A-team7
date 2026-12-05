package servlet.dropdown;

import database.TableConfig;

import util.SqlBuilder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;

public class DropdownDAO {
	
	private static SqlBuilder selectFrom(TableConfig config) {
	    SqlBuilder sb = new SqlBuilder();
	    sb.addString("SELECT " + config.idCol() + ", " + config.nameCol()); if (config.imageCol() != null) sb.addString(", " + config.imageCol());
	    sb.addString(" FROM " + config.table());
	    return sb;
	}
	
	private static DropdownItem toItem(ResultSet rs, TableConfig config) throws SQLException {
	    return new DropdownItem(
	        rs.getInt(config.idCol()),
	        rs.getString(config.nameCol()),
	        config.imageCol() != null ? rs.getString(config.imageCol()) : null
	    );
	}

    public ArrayList<DropdownItem> search(TableConfig config, DropdownRequest requestInfo, Connection dbConnection) {
        String searchTerm = requestInfo.getSearchTerm();
        List<Integer> excludeList = requestInfo.getExcludeList();
        
        SqlBuilder sb = selectFrom(config);
        
        sb.addString(" WHERE ");
        
        if (!excludeList.isEmpty()) {
            sb.addString(config.idCol() + " NOT IN (").addManyInts(excludeList).addString(")")
              .addString(" AND ");
        }
        
        if (config.activeCol() != null) {
            sb.addString(config.activeCol() + " = 'Active'")
              .addString(" AND ");
        }
        
        sb.addString("(" + config.nameCol() + " LIKE ? OR " + config.nameCol() + " LIKE ?)")
          .addParam(searchTerm + "%").addParam("% " + searchTerm + "%");
        
        sb.addString(" ORDER BY " + config.nameCol())
          .addString(" LIMIT 5");

        try (PreparedStatement ps = sb.build(dbConnection);
        	 ResultSet rs = ps.executeQuery()) {
        	
        	ArrayList<DropdownItem> resultsList = new ArrayList<>();
        	while (rs.next()) resultsList.add(toItem(rs, config));
            return resultsList;
        } 
        catch (SQLException e) {
            throw new RuntimeException(config.table() + " search failed: " + e.getMessage(), e);
        }
    }
    
    public Map<Integer, DropdownItem> all(TableConfig config, Connection dbConnection) {
    	SqlBuilder sb = selectFrom(config);
        if (config.activeCol() != null) sb.addString(" WHERE " + config.activeCol() + " = 'Active'");
        sb.addString(" ORDER BY " + config.nameCol());
                
        try (PreparedStatement ps = sb.build(dbConnection);
           	 ResultSet rs = ps.executeQuery()) {
        	
        	Map<Integer, DropdownItem> map = new LinkedHashMap<>();
        	while (rs.next()) {
                DropdownItem item = toItem(rs, config);
                map.put(item.getId(), item);
            }
            
            return map;
        } 
        catch (SQLException e) {
            throw new RuntimeException(config.table() + " load all failed: " + e.getMessage(), e);
        }
    }
}