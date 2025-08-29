package org.payroc.Helpers;

import com.google.gson.JsonObject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServletHelpers {

    public ServletHelpers() {
    }

    public static JsonObject getFileErrorJson(String filePath) {
        JsonObject errorObject = ServletHelpers.getErrorJson("File not found.");
        errorObject.addProperty("path", filePath);
        return errorObject;
    }

    public static String getStringErrorJson(String errorMessage) {
        return String.valueOf(ServletHelpers.getJsonResponse("error", errorMessage));
    }

    public static JsonObject getErrorJson(String errorMessage) {
        JsonObject errorObject = new JsonObject();
        errorObject.addProperty("error", errorMessage);
        return errorObject;
    }
    public static String getStringMessageJson (String message){
        return String.valueOf(ServletHelpers.getJsonResponse("message", message));
    }
    public static JsonObject getJsonResponse(String property, String message) {
        JsonObject messageObject = new JsonObject();
        messageObject.addProperty(property, message);
        return messageObject;
    }

    public static String getDateTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd:HH:mm:ss:SS");
        return now.format(formatter);
    }
}
