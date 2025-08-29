package org.payroc;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class AuthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String token = req.getHeader("Authorization");

        if (isValidToken(token)) {
            // Process the request
            resp.getWriter().println("Welcome! Your token is valid.");
        } else {
            // Invalid or missing token; return 401 Unauthorized
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().println("Unauthorized. Please log in.");
        }
    }

    private boolean isValidToken(String token) {
        // Perform token validation logic here
        // For simplicity, this example assumes any non-empty token is valid
        return token != null && !token.isEmpty();
    }
}

