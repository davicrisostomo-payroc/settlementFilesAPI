package org.payroc.Helpers;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JsonRequestBodyVerifier {
    public static boolean isJsonRequestBodyInvalid(HttpServletRequest request){
        try {
            request.getReader();
        } catch (IOException e) {
            return true;
        }
        return false;
    }
    public static boolean isJsonRequestBodyEmpty(HttpServletRequest request){
        return isJsonRequestBodyInvalid(request) || request.getContentLength() == 0;
    }
    public static List<String> getUnexpectedKeys(JsonObject requestBody, String... expectedKeys) {

        List<String> expectedKeysList = Arrays.asList(expectedKeys);
        List<String> unexpectedKeys = new ArrayList<>();

        for (String key : requestBody.keySet())
            if (!expectedKeysList.contains(key)) unexpectedKeys.add(key);

        return unexpectedKeys;
    }
    public static List<String> getMissingKeys(JsonObject requestBody, String... mandatoryKeys) {

        List<String> missingKeys = new ArrayList<>();

        for (String key : mandatoryKeys)
            if (!requestBody.has(key)) missingKeys.add(key);

        return missingKeys;
    }
    public static JsonObject getJsonRequestBody(HttpServletRequest request) throws IOException {
        if (isJsonRequestBodyInvalid(request)) return null;
        return JsonParser.parseReader(request.getReader()).getAsJsonObject();
    }
}
