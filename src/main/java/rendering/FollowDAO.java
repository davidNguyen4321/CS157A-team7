package rendering;

import util.SqlBuilder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FollowDAO {

    // ids of the users this user follows
    public static List<Integer> findFollowingIds(int followerId, Connection dbConnection) {
        SqlBuilder sb = new SqlBuilder();
        sb.addString("SELECT following_id FROM follow WHERE follower_id = ?").addParam(followerId);
        try (PreparedStatement ps = sb.build(dbConnection);
             ResultSet rs = ps.executeQuery()) {
            List<Integer> ids = new ArrayList<>();
            while (rs.next()) ids.add(rs.getInt("following_id"));
            return ids;
        }
        catch (SQLException e) {
            throw new RuntimeException("Follow list load failed: " + e.getMessage(), e);
        }
    }
}