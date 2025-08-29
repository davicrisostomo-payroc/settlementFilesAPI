package org.payroc.DAO;

import java.sql.*;

class PreparedStatementExecutor {
    public static ResultSet executeQuery(String sql, Object... params) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        PreparedStatementExecutor.setParameters(stmt, params);
        return stmt.executeQuery();
    }

    public static int executeCreate(String sql, Object... params) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        PreparedStatementExecutor.setParameters(stmt, params);
        return stmt.executeUpdate();
    }

    public static int executeUpdate(String sql, Object... params) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        PreparedStatementExecutor.setParameters(stmt, params);
        return stmt.executeUpdate();
    }

    private static void setParameters(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }
    public static void closeResources(ResultSet rs) {
        if (rs != null) {
            try {
                Statement stmt = rs.getStatement();
                if (stmt != null) {
                    Connection conn = stmt.getConnection();
                    rs.close();
                    stmt.close();
                    if (conn != null) {
                        conn.close();
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error closing resources:" + e);
            }
        }
    }
}
