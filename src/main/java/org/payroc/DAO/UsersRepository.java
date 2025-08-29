package org.payroc.DAO;

import org.payroc.Models.User;

import java.util.List;

public interface UsersRepository {
    public User getUserByUsername(String username);
    public User getUserByUserId(Long userId);
    public List<User> getAllUsers();
    public boolean addUser(org.payroc.Models.User user);
    public boolean updateUserPassword(Long id, String newPass);
    public boolean updateUserRole(User user);
    public boolean deleteUserById(Long userId);
}
