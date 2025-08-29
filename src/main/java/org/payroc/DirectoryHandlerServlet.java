package org.payroc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
//import org.payroc.Helpers.Messages;
import org.payroc.Helpers.Paths;
import org.payroc.Helpers.ServletHelpers;
import org.payroc.Helpers.SummaryJSONProperties;
import org.payroc.Models.Status;
//import org.payroc.Service.AuthenticatedUsersPoolManager;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLDecoder;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DirectoryHandlerServlet extends HttpServlet {
    /*
     * @Deprecated
     * private final AuthenticatedUsersPoolManager authenticatedUsers;
     * 
     * @Deprecated
     * public DirectoryHandlerServlet(AuthenticatedUsersPoolManager
     * authenticatedUsers) {
     * this.authenticatedUsers = authenticatedUsers;
     * }
     */

    public DirectoryHandlerServlet() {

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String jsonResponse = "";

        /*
         * if (!authenticatedUsers.wasSessionApproved(request))
         * jsonResponse = ServletHelpers.getStringErrorJson(Messages.INVALID_SESSION);
         * else
         */
        jsonResponse = this.getDirectoryJson(request.getQueryString()).toString();

        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().write(jsonResponse);
    }

    private JsonObject getDirectoryJson(String queryString) {
        File[] subDirectories = this.getDirectories();
        JsonArray jsonArray = new JsonArray();
        Map<String, String> queryParameters = this.getRequestParameters(queryString);
        // Check if subDirectories is null (e.g., due to an I/O error)
        if (subDirectories == null)
            return ServletHelpers.getFileErrorJson("Unable to list subdirectories.");

        for (File subDir : subDirectories) {

            String folderName = subDir.getName();
            File summaryFile = new File(subDir, "summary.json");

            if (!summaryFile.exists())
                continue;

            try {
                JsonObject innerJsonObject = this.getSummaryJson(queryParameters, folderName, summaryFile);
                if (innerJsonObject != null)
                    jsonArray.add(innerJsonObject);
            } catch (IOException e) {
                return ServletHelpers.getFileErrorJson("summary.json");
            } catch (RuntimeException e) {
                return ServletHelpers.getErrorJson(e.getMessage());
            }

        }

        JsonObject directoriesJson = new JsonObject();
        directoriesJson.add("data", jsonArray);
        return directoriesJson;
    }

    private File[] getDirectories() {
        File file = new File(Paths.SETTLEMENT_FOLDERS_DIRECTORY);
        return file.isDirectory() ? file.listFiles(File::isDirectory) : null;
    }

    private Map<String, String> getRequestParameters(String queryString) {
        Map<String, String> queryParameters = new HashMap<>();

        if (queryString == null)
            return queryParameters;

        String[] queryArray = queryString.split("&");

        for (String s : queryArray) {
            String[] keyValuePair = s.split("=");

            if (keyValuePair.length == 1 || keyValuePair[1].isEmpty())
                continue;

            queryParameters.put(keyValuePair[0], keyValuePair[1]);
        }
        return queryParameters;
    }

    private JsonObject getSummaryJson(Map<String, String> queryParameters, String folderName, File summaryFile)
            throws IOException {
        FileReader fileReader = new FileReader(summaryFile);
        // Parse the file content once and store the result
        JsonObject summaryObject = parseJsonObjectFromFile(fileReader);
        if (summaryObject == null)
            return null;
        summaryObject.addProperty("folderName", folderName);
        return (queryParameters.isEmpty() || this.validateQueryParameters(queryParameters, summaryObject))
                ? summaryObject
                : null;
    }

    private boolean validateQueryParameters(Map<String, String> queryParameters, JsonObject summaryObject) {
        for (String key : queryParameters.keySet()) {
            if (!validateValue(key, queryParameters.get(key), summaryObject))
                return false;
        }
        return true;
    }

    private boolean validateValue(String key, String value, JsonObject summaryObject) {
        switch (key) {
            case "folderName":
                return this.folderNameContains(value, summaryObject);
            case "terminal":
                return this.hasTerminals(value, summaryObject);
            case "status":
                return this.hasStatus(value, summaryObject);
            case "editedBy":
                return this.hasName(value, summaryObject);
            case "editDate":
                return this.hasDate(value, summaryObject);
            case "merchant":
                return this.hasMerchant(value, summaryObject);
            case "payrocMID":
                return this.hasMID(value, summaryObject);
            default:
                throw new RuntimeException(key + " is not a recognized field.");
        }
    }

    private boolean folderNameContains(String queryFolderName, JsonObject summaryObject) {
        String folderName = summaryObject.get("folderName").getAsString();
        queryFolderName = this.getDecodedQueryParameter(queryFolderName);
        Pattern pattern = Pattern.compile(queryFolderName);
        Matcher matcher = pattern.matcher(folderName);
        return matcher.find();
    }

    private String getDecodedQueryParameter(String queryParameter) {
        try {
            return URLDecoder.decode(queryParameter, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            System.out.println(e.getMessage());
            return queryParameter;
        }
    }

    private boolean hasTerminals(String queryTerminal, JsonObject summaryObject) {
        String[] summaryTerminals = getJsonValueAsArray(summaryObject, SummaryJSONProperties.INCLUDED_TERMINALS);
        return Arrays.asList(summaryTerminals).contains("\"" + queryTerminal + "\"");
    }

    private boolean hasStatus(String queryStatus, JsonObject summaryObject) {
        String summaryStatus = String.valueOf(summaryObject.get(SummaryJSONProperties.STATUS));
        return (summaryStatus.equals("null") && queryStatus.equalsIgnoreCase(Status.NEW.toString())) ||
                summaryStatus.equals("\"" + queryStatus + "\"");
    }

    private boolean hasName(String queryName, JsonObject summaryObject) {
        String summaryName = String.valueOf(summaryObject.get(SummaryJSONProperties.EDITED_BY));
        return !summaryName.equals("null") || summaryName.equals("\"" + queryName + "\"");
    }

    private boolean hasDate(String queryDate, JsonObject summaryObject) {
        if (!queryDate.matches("\\d{4}-\\d{2}-\\d{2}"))
            throw new RuntimeException(queryDate + " is not valid format for field editDate.");
        String summaryDate = String.valueOf(summaryObject.get(SummaryJSONProperties.LAST_EDIT_DATE));
        return !summaryDate.equals("null") || summaryDate.contains(queryDate);
    }

    private boolean hasMerchant(String queryMerchant, JsonObject summaryObject) {
        String[] summaryMerchants = getJsonValueAsArray(summaryObject, SummaryJSONProperties.INCLUDED_MERCHANTS);
        String finalQueryMerchant = queryMerchant.replace("%20", " ");
        for (String merchant : summaryMerchants) {
            if (merchant.toLowerCase().contains(finalQueryMerchant.toLowerCase()))
                return true;
        }
        return false;
    }

    private boolean hasMID(String queryMID, JsonObject summaryObject) {
        String[] summaryMIDs = getJsonValueAsArray(summaryObject, SummaryJSONProperties.INCLUDED_PAYROC_MIDs);
        return Arrays.asList(summaryMIDs).contains("\"" + queryMID + "\"");
    }

    private String[] getJsonValueAsArray(JsonObject summaryObject, String jsonKey) {
        return String.valueOf(summaryObject.get(jsonKey))
                .replace("[", "")
                .replace("]", "")
                .split(",");
    }

    private JsonObject parseJsonObjectFromFile(FileReader fileReader) throws IOException {
        JsonElement jsonElement = JsonParser.parseReader(fileReader);
        if (jsonElement.isJsonObject()) {
            return jsonElement.getAsJsonObject();
        } else {
            return null;
        }
    }
}