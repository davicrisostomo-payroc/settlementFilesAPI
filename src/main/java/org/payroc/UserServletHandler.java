package org.payroc;

import com.google.gson.JsonObject;
import org.payroc.Helpers.JsonRequestBodyVerifier;
import org.payroc.Helpers.Messages;
import org.payroc.Helpers.ServletHelpers;
import org.payroc.Helpers.UserPropertiesValidator;
import org.payroc.Models.Role;
import org.payroc.Service.AuthenticatedUsersPoolManager;
import org.payroc.Service.UserService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/users/*")
public class UserServletHandler extends HttpServlet {
    UserService userService;
    AuthenticatedUsersPoolManager authenticatedUsers;

    public UserServletHandler(UserService userService, AuthenticatedUsersPoolManager authenticatedUsers){
        this.userService = userService;
        this.authenticatedUsers = authenticatedUsers;
    }
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonObject jsonResponse;
        String userId = request.getPathInfo() == null ? "" : request.getPathInfo().substring(1);

        if (!authenticatedUsers.wasSessionApproved(request))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_SESSION);
        else if (!authenticatedUsers.isUserAdmin(request))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_USER_CREDENTIALS);
        else if (userId.isEmpty())
            jsonResponse = userService.getAllUsers();
        else if (!UserPropertiesValidator.canConvertToInteger(userId))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_USER_ID);
        else jsonResponse = userService.getUserJsonObjectById(Long.parseLong(userId));

        response.setContentType("application/json");
        response.getWriter().write(String.valueOf(jsonResponse));
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonObject jsonResponse;
        String userName = request.getParameter("userName");
        String userRole = request.getParameter("userRole");
        String password = request.getParameter("password");

        if (!authenticatedUsers.wasSessionApproved(request))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_SESSION);
        else if (!authenticatedUsers.isUserAdmin(request))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_USER_CREDENTIALS);
        else if ("".equals(userName) || userName == null)
            jsonResponse = ServletHelpers.getErrorJson(Messages.MISSING_FIELD+"userName.");
        else if ("".equals(userRole) || userRole == null)
            jsonResponse = ServletHelpers.getErrorJson(Messages.MISSING_FIELD+"userRole.");
        else if ("".equals(password) || password == null)
            jsonResponse = ServletHelpers.getErrorJson(Messages.MISSING_FIELD+"password.");

        else {
            try { jsonResponse = userService.addUser(userName, password, userRole); }
            catch (IllegalArgumentException e) { jsonResponse = ServletHelpers.getErrorJson(e.getMessage());}
        }

        response.setContentType("application/json");
        response.getWriter().write(String.valueOf(jsonResponse));
    }

    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonObject jsonResponse;
        String[] pathInfo = request.getPathInfo() != null ? request.getPathInfo().split("/") : null;
        String userID = pathInfo != null ? pathInfo[1] : "";
        String requestType = (pathInfo == null || pathInfo.length != 3) ? "" : pathInfo[2];
        JsonObject requestBody = JsonRequestBodyVerifier.getJsonRequestBody(request);
        jsonResponse = handleUpdatePassRequest(request, Integer.parseInt(userID), requestBody);
 
        if (!isSessionValid(request))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_SESSION);
        else if (!isValidResourceType(requestType, "updatePassword", "updateRole"))
            jsonResponse = ServletHelpers.getErrorJson("Resource not found.");
        else if (isUserIdInvalid(userID))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_USER_ID);
        else if (JsonRequestBodyVerifier.isJsonRequestBodyEmpty(request))
            jsonResponse = ServletHelpers.getErrorJson("Missing request body.");
        else if (JsonRequestBodyVerifier.isJsonRequestBodyInvalid(request))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_JSON_FORMAT);
        else if ("updatePassword".equals(requestType))
            jsonResponse = handleUpdatePassRequest(request, Integer.parseInt(userID), requestBody);
        else
            jsonResponse = handleUpdateRoleRequest(request, Integer.parseInt(userID), requestBody);

        response.setContentType("application/json");
        response.getWriter().write(String.valueOf(jsonResponse));
    }

    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonObject jsonResponse;
        String userId = request.getPathInfo() == null ? "" : request.getPathInfo().substring(1);

        if (!isSessionValid(request))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_SESSION);
        else if(userId.isEmpty())
            jsonResponse = ServletHelpers.getErrorJson("User id missing in the path.");
        else if(isUserIdInvalid(userId))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_USER_ID);
        else if (!authenticatedUsers.isUserAdmin(request))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_USER_CREDENTIALS);
        else if (!userService.doesUserExist(Long.parseLong(userId)))
            jsonResponse = ServletHelpers.getErrorJson(Messages.USER_NOT_FOUND);
        else
            jsonResponse = userService.deleteUser(Long.parseLong(userId));

        response.setContentType("application/json");
        response.getWriter().write(String.valueOf(jsonResponse));
    }
    private boolean isSessionValid(HttpServletRequest request) {
        return authenticatedUsers.wasSessionApproved(request);
    }
    private boolean isValidResourceType(String requested, String... requestTypes) {
        for (String requestType : requestTypes) if (requestType.equals(requested)) return true;
        return false;
    }
    private boolean isUserIdInvalid(String userID) {
        return !UserPropertiesValidator.canConvertToInteger(userID) || Integer.parseInt(userID) < 0;
    }
    private JsonObject handleUpdatePassRequest(HttpServletRequest request, int userId, JsonObject requestBody){
        JsonObject jsonResponse;
        List<String> invalidKeys = JsonRequestBodyVerifier.getUnexpectedKeys(requestBody, "currentPass", "newPass");
        List<String> missingKeys = JsonRequestBodyVerifier.getMissingKeys(requestBody, "currentPass", "newPass");

        if (!invalidKeys.isEmpty())
            jsonResponse = ServletHelpers.getErrorJson(String.format(Messages.UNEXPECTED_KEYS, invalidKeys));
        else if (!missingKeys.isEmpty())
            jsonResponse = ServletHelpers.getErrorJson(String.format(Messages.KEYS_MISSING, missingKeys));
        else if (userId != authenticatedUsers.getAuthenticatedUserId(request))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_USER_CREDENTIALS);
        else if (!this.isCurrentPassValid(userId, requestBody))
            jsonResponse = ServletHelpers.getErrorJson(Messages.VERIFICATION_FAILED);
        else {
            try {
                userService.updatePassword((long)userId, requestBody.get("newPass").getAsString());
                jsonResponse = userService.getUserJsonObjectById((long)userId);
            } catch ( IllegalArgumentException e ) {
                jsonResponse = ServletHelpers.getErrorJson(e.getMessage());
            }
        }
        return jsonResponse;
    }
    private JsonObject handleUpdateRoleRequest(HttpServletRequest request, int userId, JsonObject requestBody){
        JsonObject jsonResponse;
        List<String> invalidKeys = JsonRequestBodyVerifier.getUnexpectedKeys(requestBody, "newRole");
        List<String> missingKeys = JsonRequestBodyVerifier.getMissingKeys(requestBody, "newRole");

        if (!invalidKeys.isEmpty())
            jsonResponse = ServletHelpers.getErrorJson(String.format(Messages.UNEXPECTED_KEYS, invalidKeys));
        else if (!missingKeys.isEmpty())
            jsonResponse = ServletHelpers.getErrorJson(String.format(Messages.KEYS_MISSING, missingKeys));
        else if (!authenticatedUsers.isUserAdmin(request))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_USER_CREDENTIALS);
        else if (!UserPropertiesValidator.isRoleValid(requestBody.get("newRole").getAsString()))
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_ROLE);
        else if (userId == authenticatedUsers.getAuthenticatedUserId(request))
            jsonResponse = ServletHelpers.getErrorJson("Should a user be able to set its own role?");
        else {
            userService.updateUserRole((long)userId, Role.getRole(requestBody.get("newRole").getAsString()));
            jsonResponse = userService.getUserJsonObjectById((long)userId);
        }
        return jsonResponse;
    }
    private boolean isCurrentPassValid(int userId, JsonObject requestBody) {
        return userService.doesPasswordMatch(
                (long)userId,
                requestBody.get("currentPass").toString().replaceAll("\"", ""));
    }
}
