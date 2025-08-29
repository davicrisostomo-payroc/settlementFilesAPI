package org.payroc.Helpers;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.payroc.Models.User;

import java.util.List;

public class UserToJsonConverter {
    private static final Gson gson = new Gson();
    public static JsonObject convertUsersToJson(List<User> users){
        JsonArray jsonArray = getJsonArrayOfUsers(users);
        JsonObject resultObject = new JsonObject();
        resultObject.add("data", jsonArray);
        return resultObject;
    }
    private static JsonArray getJsonArrayOfUsers(List<User> users){
        JsonArray jsonArray = new JsonArray();
        for (User user : users){
            jsonArray.add(convertUserToJson(user));
        }
        return jsonArray;
    }
    public static JsonObject convertUserToJson(User user){
        if (user == null) return new JsonObject();
        JsonObject userJsonObject = gson.toJsonTree(user).getAsJsonObject();
        userJsonObject.remove("password");
        return userJsonObject;
    }
}
