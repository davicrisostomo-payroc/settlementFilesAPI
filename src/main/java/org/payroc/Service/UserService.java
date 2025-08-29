package org.payroc.Service;

import com.google.gson.JsonObject;
import org.payroc.Models.Role;

public interface UserService {

    public JsonObject getAllUsers();
    public JsonObject getUserByName(String userName);
    public JsonObject addUser(String userName, String password, String role);
    public JsonObject deleteUser(Long id);
    public void updatePassword(Long id, String newPassword);
    public boolean isUserAdmin(Long id);
    public void updateUserRole(Long id, Role newRole);
    public JsonObject getUserJsonObjectById(Long id);
    public JsonObject getUserById(Long id);
    public boolean userNameAlreadyInUse(String userName);
    public boolean doesPasswordMatch(Long id, String password);
    public boolean doesUserExist(Long userId);

}
