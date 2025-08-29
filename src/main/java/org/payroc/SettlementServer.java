package org.payroc;

//import com.google.gson.Gson;
//import com.google.gson.reflect.TypeToken;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.FilterHolder;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.servlets.CrossOriginFilter;
//import org.payroc.DAO.UsersDAO;
//import org.payroc.DAO.UsersRepository;
//import org.payroc.Service.AuthenticatedUsersPoolManager;
//import org.payroc.Service.UserJsonService;
//import org.payroc.Service.UserService;

import javax.servlet.DispatcherType;
//import java.io.IOException;
//import java.lang.reflect.Type;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.sql.*;
//import java.util.Map;
import java.util.EnumSet;

public class SettlementServer {
    public static void main(String[] args) {

        Server server = new Server(8080);

        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/settlement_files");

        // Configure CORS filter
        FilterHolder cors = context.addFilter(CrossOriginFilter.class, "/*", EnumSet.of(DispatcherType.REQUEST));
        cors.setInitParameter(CrossOriginFilter.ALLOWED_ORIGINS_PARAM, "*");
        cors.setInitParameter(CrossOriginFilter.ALLOWED_METHODS_PARAM, "GET,POST,PUT,DELETE,OPTIONS,HEAD");
        cors.setInitParameter(CrossOriginFilter.ALLOWED_HEADERS_PARAM, "X-Requested-With,Content-Type,Accept,Origin");
        cors.setInitParameter(CrossOriginFilter.ALLOW_CREDENTIALS_PARAM, "true");
        cors.setInitParameter(CrossOriginFilter.EXPOSED_HEADERS_PARAM, "Content-Type,Authorization");

        // UsersRepository usersRepository = UsersDAO.getInstance();
        // UserService userService = new UserJsonService(usersRepository);
        // AuthenticatedUsersPoolManager authenticatedUsers =
        // AuthenticatedUsersPoolManager.getInstance(usersRepository);

        ServletHolder resourceHandlerServletHolder = new ServletHolder(new ResourceHandlerServlet());
        context.addServlet(resourceHandlerServletHolder, "/resource");

        ServletHolder directoryHandlerServletHolder = new ServletHolder(
                new DirectoryHandlerServlet());
        context.addServlet(directoryHandlerServletHolder, "/getSummary");

        ServletHolder summaryStatusUpdateHandlerServlet = new ServletHolder(
                new SummaryStatusUpdateHandlerServlet());
        context.addServlet(summaryStatusUpdateHandlerServlet, "/updateSummaryStatus");
        /*
         * ServletHolder userServletHandler = new ServletHolder(new
         * UserServletHandler(userService, authenticatedUsers));
         * context.addServlet(userServletHandler, "/users/*");
         * 
         * ServletHolder loginServletHolder = new ServletHolder(new
         * LoginServlet(authenticatedUsers));
         * context.addServlet(loginServletHolder, "/session");
         */

        server.setHandler(context);
        try {
            server.start();
            server.join();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}