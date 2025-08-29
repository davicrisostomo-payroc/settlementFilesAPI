package org.payroc;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.payroc.Helpers.Messages;
import org.payroc.Helpers.ServletHelpers;
import org.payroc.Service.AuthenticatedUsersPoolManager;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class LoginServlet extends HttpServlet {

    AuthenticatedUsersPoolManager authenticatedUsers;
    public LoginServlet(AuthenticatedUsersPoolManager authenticatedUsers){
        this.authenticatedUsers = authenticatedUsers;
    }
    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Extract username and password from the request
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        JsonObject jsonResponse;
        response.setContentType("application/json");
        String session = this.authenticatedUsers.authenticateUser(username, password);
        // Validate the credentials
        if (!"".equals(session)) {
            jsonResponse = JsonParser.parseString(session).getAsJsonObject();
            response.setStatus(HttpServletResponse.SC_OK);
        } else {
            // Invalid credentials, show an error message or redirect to the login page
            jsonResponse = ServletHelpers.getErrorJson(Messages.INVALID_USER_CREDENTIALS);
        }

        response.getWriter().write(String.valueOf(jsonResponse));
    }
    @Override
    public void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        // Extract username and password from the request
        String sessionId = request.getParameter("sessionId");
        String responseJson = this.authenticatedUsers.removeSession(sessionId) ?
                ServletHelpers.getStringMessageJson("Bye.") : ServletHelpers.getStringMessageJson("¯\\_( ͡❛ ͜ʖ ͡❛)_/¯");

        response.setContentType("application/json");
        response.getWriter().write(responseJson);
    }
}

