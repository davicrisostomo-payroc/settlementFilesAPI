package org.payroc.Service;

import com.google.gson.JsonObject;
import org.payroc.DAO.UsersRepository;
import org.payroc.Helpers.UserToJsonConverter;
import org.payroc.Models.User;
import org.payroc.Helpers.Messages;
import org.payroc.Helpers.UserPropertiesValidator;
import org.payroc.Models.Role;

import java.util.List;

public class UserJsonService implements UserService{

    private final UsersRepository usersRepository;

    public UserJsonService(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }
    public JsonObject addUser(String userName, String password, String role) throws IllegalArgumentException{
        if (!areUserParametersValid(userName, password, role)) return null;
        if (userNameAlreadyInUse(userName))
            throw new IllegalArgumentException(Messages.USER_ALREADY_EXIST);

        User newUser = new User(userName, UserPropertiesValidator.getHashedPass(password), Role.getRole(role));
        return usersRepository.addUser(newUser) ? this.getUserByName(newUser.getName()) : null;
    }
    public JsonObject deleteUser(Long userId){
        User user = usersRepository.getUserByUserId(userId);
        usersRepository.deleteUserById(user.getId());
        return UserToJsonConverter.convertUserToJson(user);
    }
    public void updatePassword(Long userId, String newPassword) {
        User user = usersRepository.getUserByUserId(userId);
        if (user == null)
            throw new RuntimeException(Messages.USER_NOT_FOUND);
        if (!UserPropertiesValidator.isPasswordValid(newPassword))
            throw new IllegalArgumentException(Messages.INVALID_PASSWORD);

        String newHashedPass = UserPropertiesValidator.getHashedPass(newPassword);
        usersRepository.updateUserPassword(user.getId(), newHashedPass);
    }
    public boolean isUserAdmin(Long userId) {
        User user = usersRepository.getUserByUserId(userId);
        if (user == null)
            throw new RuntimeException(Messages.USER_NOT_FOUND);

        return user.getRole()==Role.ADMIN;
    }
    public void updateUserRole(Long userId, Role newRole) {
        User user = usersRepository.getUserByUserId(userId);
        if (user == null)
            throw new RuntimeException(Messages.USER_NOT_FOUND);

        user.setRole(newRole);
        usersRepository.updateUserRole(user);
    }
    public JsonObject getAllUsers(){
        List<User> users = usersRepository.getAllUsers();
        return UserToJsonConverter.convertUsersToJson(users);
    }
    public JsonObject getUserById(Long userId){
        User user = usersRepository.getUserByUserId(userId);
        return UserToJsonConverter.convertUserToJson(user);
    }
    public JsonObject getUserByName(String userName){
        User user = usersRepository.getUserByUsername(userName);
        return UserToJsonConverter.convertUserToJson(user);
    }
    public JsonObject getUserJsonObjectById(Long userId){
        User user = usersRepository.getUserByUserId(userId);
        return UserToJsonConverter.convertUserToJson(user);
    }
    public boolean userNameAlreadyInUse(String userName){
        return usersRepository.getUserByUsername(userName) != null;
    }
    public boolean doesPasswordMatch(Long userId, String password) {
        User user = usersRepository.getUserByUserId(userId);
        if (user == null) throw new RuntimeException(Messages.USER_NOT_FOUND);

        return UserPropertiesValidator.validatePassword(password, user.getPassword());
    }
    public boolean doesUserExist(Long userId) {
        return getUserById(userId) != null;
    }

    private boolean areUserParametersValid (String userName, String password, String role) {
        if (!UserPropertiesValidator.isUsernameValid(userName))
            throw new IllegalArgumentException(Messages.INVALID_USER_NAME);
        if (!UserPropertiesValidator.isPasswordValid(password))
            throw new IllegalArgumentException(Messages.INVALID_PASSWORD);
        if (!UserPropertiesValidator.isRoleValid(role))
            throw new IllegalArgumentException(Messages.INVALID_ROLE);
        return true;
    }
}