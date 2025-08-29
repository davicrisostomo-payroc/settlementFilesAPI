package org.payroc.Helpers;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ServletResponseHelper {
    public static void successResponse(HttpServletResponse resp, String message){
        writeResponse(resp, HttpServletResponse.SC_OK, message, false);
    }
    public static void badRequestResponse(HttpServletResponse resp, String message){
        writeResponse(resp, HttpServletResponse.SC_BAD_REQUEST, message, true);
    }
    public static void exceptionMessage(HttpServletResponse resp, String message){
        writeResponse(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, message, true);
    }
    public static void unauthorizedResponse(HttpServletResponse resp, String message){
        writeResponse(resp, HttpServletResponse.SC_UNAUTHORIZED, message, true);
    }
    public static void resourceNotFoundResponse(HttpServletResponse resp, String resource){
        String message = String.format(Messages.RESOURCE_NOT_FOUND, resource);
        writeResponse(resp, HttpServletResponse.SC_NOT_FOUND, message, true);
    }
    private static void writeResponse(HttpServletResponse resp, int status, String message, boolean isError){
        String jsonMsg = isError ? ServletHelpers.getStringErrorJson(message) :
                ServletHelpers.getStringMessageJson(message);
        try {
            resp.setStatus(status);
            resp.getWriter().write(jsonMsg);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
