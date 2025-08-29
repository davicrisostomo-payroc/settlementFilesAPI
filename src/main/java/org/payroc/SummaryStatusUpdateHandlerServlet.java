package org.payroc;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.payroc.Helpers.Messages;
import org.payroc.Helpers.Paths;
import org.payroc.Helpers.ServletHelpers;
import org.payroc.Helpers.SummaryJSONProperties;
import org.payroc.Models.Status;
//import org.payroc.Service.AuthenticatedUsersPoolManager;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class SummaryStatusUpdateHandlerServlet extends HttpServlet {
    /*
    @Deprecated
    private final AuthenticatedUsersPoolManager authenticatedUsers;
    @Deprecated
    public SummaryStatusUpdateHandlerServlet (AuthenticatedUsersPoolManager authenticatedUsers){
        this.authenticatedUsers = authenticatedUsers;
    }
    */

    public SummaryStatusUpdateHandlerServlet (){
    }

    public void doPut (HttpServletRequest request, HttpServletResponse response) throws IOException {
        String jsonResponse = "";
        String folder = request.getParameter("folder"); // Get folder name from request parameter
        String status = request.getParameter("status"); // Get file name from request parameter
/*
        if (!authenticatedUsers.wasSessionApproved(request))
            jsonResponse = Messages.INVALID_SESSION;
             */
        if (folder == null)
            jsonResponse = ServletHelpers.getErrorJson(Messages.MISSING_FOLDER_PARAMETER).toString();
        else if (status == null)
            jsonResponse = ServletHelpers.getErrorJson(Messages.MISSING_STATUS_PARAMETER).toString();
        else jsonResponse = this.processSummaryUpdateRequest(folder, status/*, authenticatedUsers.getUserAuthenticatedName(request)*/);

        response.setContentType("application/json");
        response.getWriter().write(jsonResponse);
    }
    private String processSummaryUpdateRequest(String folder, String status /*, String userName*/) {

        String filePath = Paths.SETTLEMENT_FOLDERS_DIRECTORY + "/" + folder + "/summary.json";
        JsonObject jsonObject = this.summaryJson(filePath);
        Status verifiedStatus = Status.getStatus(status);

        if (jsonObject.has("error"))
            return jsonObject.toString();
        if (verifiedStatus == null)
            return ServletHelpers.getErrorJson(status+" is not a valid status").toString();

        // Update the JSON object with the new status
        jsonObject.addProperty(SummaryJSONProperties.STATUS, verifiedStatus.toString());
        //jsonObject.addProperty(SummaryJSONProperties.EDITED_BY, userName);
        jsonObject.addProperty(SummaryJSONProperties.LAST_EDIT_DATE, ServletHelpers.getDateTime());
        return updateSummaryJson(jsonObject, filePath).toString();
    }
    private JsonObject summaryJson(String filePath) {
        try (FileReader fileReader = new FileReader(filePath)) {
            return JsonParser.parseReader(fileReader).getAsJsonObject();
        } catch (IOException e){
            return ServletHelpers.getFileErrorJson(this.getWrongPath(filePath));
        }
    }
    private JsonObject updateSummaryJson(JsonObject jsonObject, String filePath){
        try (FileWriter writer = new FileWriter(filePath)){
            Gson gson = new Gson();
            gson.toJson(jsonObject, writer);
        } catch (IOException e){
            return ServletHelpers.getFileErrorJson(this.getWrongPath(filePath));
        }
        return jsonObject;
    }
    private String getWrongPath(String filePath){
        String[] wrongPath = filePath.split("/");
        return wrongPath[wrongPath.length-2]+"/"+wrongPath[wrongPath.length-1];
    }
}

