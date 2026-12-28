package app;

import java.sql.*;
import java.util.*;

public class Db {
    static {
        try {
            Class.forName("org.h2.Driver");
            String sql = new String(Db.class.getResourceAsStream("/database.sql").readAllBytes());
            try (Connection c = open(); Statement s = c.createStatement()) { s.execute(sql); }
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    static Connection open() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:./blooddb", "sa", "");
    }

    static PreparedStatement prepare(Connection c, String sql, Object... values) throws SQLException {
        PreparedStatement p = c.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) p.setObject(i + 1, values[i]);
        return p;
    }

    // SELECT: returns every row as an array of text
    static List<String[]> query(String sql, Object... values) {
        try (Connection c = open(); ResultSet r = prepare(c, sql, values).executeQuery()) {
            List<String[]> rows = new ArrayList<>();
            while (r.next()) {
                String[] row = new String[r.getMetaData().getColumnCount()];
                for (int i = 0; i < row.length; i++) row[i] = r.getString(i + 1);
                rows.add(row);
            }
            return rows;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    // INSERT, UPDATE, DELETE
    static void update(String sql, Object... values) {
        try (Connection c = open()) { prepare(c, sql, values).executeUpdate(); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }
}
