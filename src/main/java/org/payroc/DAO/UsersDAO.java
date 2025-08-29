package org.payroc.DAO;

import org.payroc.Models.User;
import org.payroc.Models.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UsersDAO implements UsersRepository {
    private static final Logger logger = Logger.getLogger(UsersDAO.class.getName());
    private UsersDAO() {
    }

    public User getUserByUsername(String username) {
        String sql = "SELECT id, name, password, role FROM users WHERE name = ?";
        ResultSet rs = null;
        try {
            rs = PreparedStatementExecutor.executeQuery(sql, username);
            if (rs.next()) return getUserFromResultSet(rs);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving user by username: " + username, e);
        } finally {
            PreparedStatementExecutor.closeResources(rs);
        }
        return null;
    }

    public User getUserByUserId(Long id) {
        String sql = "SELECT id, name, password, role FROM users WHERE id = ?";
        ResultSet rs = null;
        try {
            rs = PreparedStatementExecutor.executeQuery(sql, id);
            if (rs.next()) return getUserFromResultSet(rs);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error retrieving user by id: " + id, e);
            //throw new RuntimeException("Failed to retrieve user by ID", e);
        } finally {
            PreparedStatementExecutor.closeResources(rs);
        }
        return null;
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name, role, password FROM users";
        ResultSet rs = null;
        try {
            rs = PreparedStatementExecutor.executeQuery(sql);
            while (rs.next()) {
                users.add(getUserFromResultSet(rs));
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE,"Error retrieving users.", e);
        } finally {
            PreparedStatementExecutor.closeResources(rs);
        }
        return users;
    }

    private User getUserFromResultSet(ResultSet rs) throws SQLException {
        Long id = (long) rs.getInt("id");
        String userName = rs.getString("name");
        Role role = Role.valueOf(rs.getString("role"));
        String password = rs.getString("password");

        return new User(id, userName, password, role);
    }

    public boolean addUser(User user) {
        String sql = "INSERT INTO users (name, password, role) VALUES (?, ?, ?)";
        try {
            int affectedRows = PreparedStatementExecutor.executeCreate(
                    sql,
                    user.getName(),
                    user.getPassword(),
                    user.getRole().toString());
            return affectedRows == 1;
        } catch (SQLIntegrityConstraintViolationException e) {
            logger.log(Level.SEVERE, "A user with this name already exists: " + user.getName(),e);
        } catch (SQLException e){
            logger.log(Level.SEVERE, "Error creating user: " + user.toString(), e);
        }
        return false;
    }

    public boolean updateUserPassword(Long id, String newPass) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try {
            int affectedRows = PreparedStatementExecutor.executeUpdate(sql, newPass, id);
            return affectedRows == 1;
        } catch (SQLException e){
            logger.log(Level.SEVERE, "Error updating user password.", e);
        }
        return false;
    }

    public boolean updateUserRole(User user) {
        String sql = "UPDATE users SET role = ? WHERE name = ?";
        try {
            int affectedRows = PreparedStatementExecutor.executeUpdate(sql, user.getRole().toString(), user.getName());
            return affectedRows == 1;
        } catch (SQLException e){
            logger.log(Level.SEVERE, "Error updating user role. ID:" + user.getId() + "Role:" + user.getRole(), e);
        }
        return false;
    }

    public boolean deleteUserById(Long ID) {
        String sql = "DELETE FROM users WHERE id = ?";
        try {
            int affectedRows = PreparedStatementExecutor.executeUpdate(sql, ID);
            return affectedRows == 1;
        } catch (SQLException e){
            logger.log(Level.SEVERE, "Error deleting user: " + ID, e);
        }
        return false;
    }
    public static UsersDAO getInstance(){
        return new UsersDAO();
    }
}
