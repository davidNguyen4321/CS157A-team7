package servlet.manage;

import util.SqlBuilder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import database.TableConfig;
import jakarta.servlet.http.HttpServletResponse;
import servlet.security.ServletParamException;

public class ManageDAO {

	public int add(TableConfig c, String name, String description, Connection db) {
	    SqlBuilder sb = new SqlBuilder();
	    sb.addString("INSERT INTO " + c.table() + " (" + c.nameCol() + ", " + c.descCol() + ") VALUES (?, ?)")
	      .addParam(name).addParam(description);

	    try (PreparedStatement ps = sb.build(db)) {
	        return ps.executeUpdate();
	    } catch (SQLIntegrityConstraintViolationException dup) {
	        throw new ServletParamException(HttpServletResponse.SC_CONFLICT, c.table() + " name already exists");
	    } catch (SQLException e) {
	        throw new RuntimeException(c.table() + " add failed: " + e.getMessage(), e);
	    }
	}

    public int delete(TableConfig c, List<Integer> ids, Connection db) {
        SqlBuilder sb = new SqlBuilder();
        sb.addString("DELETE FROM " + c.table() + " WHERE " + c.idCol() + " IN (")
          .addManyInts(ids)
          .addString(")");

        try (PreparedStatement ps = sb.build(db)) {
            return ps.executeUpdate();   // the DB removes the relation rows via ON DELETE CASCADE
        } catch (SQLException e) {
            throw new RuntimeException(c.table() + " delete failed: " + e.getMessage(), e);
        }
    }
}