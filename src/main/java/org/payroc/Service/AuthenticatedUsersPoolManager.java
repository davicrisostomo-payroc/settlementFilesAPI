package org.payroc.Service;

import org.payroc.DAO.UsersRepository;
import org.payroc.Models.Role;
import org.payroc.Models.User;
import org.payroc.Helpers.UserPropertiesValidator;
import org.payroc.Models.Session;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AuthenticatedUsersPoolManager {
    private static volatile AuthenticatedUsersPoolManager instance;
    private final UsersRepository usersRepository;
    private Map<String, Session> authenticatedUsers;

    private AuthenticatedUsersPoolManager(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
        this.authenticatedUsers = new HashMap<>();
        // Schedule the session cleanup task to run every hour
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(this::cleanupExpiredSessions, 0, 1, TimeUnit.HOURS);
    }

    private void cleanupExpiredSessions() {
        // Iterate over the authenticatedUsers map and remove expired sessions
        Set<String> expiredSessions = new HashSet<>();
        for (Map.Entry<String, Session> entry : authenticatedUsers.entrySet()) {
            String sessionId = entry.getKey();
            Session session = entry.getValue();
            if (session.hasSessionExpired()) {
                expiredSessions.add(sessionId);
            }
        }
        // Remove expired sessions from the map avoiding ConcurrentModificationException
        for (String expiredSession : expiredSessions) {
            authenticatedUsers.remove(expiredSession);
        }
    }

    public String getRequestToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return "";
    }

    public boolean wasSessionApproved(HttpServletRequest request) {
        String token = this.getRequestToken(request);
        return !token.isEmpty() && this.isSessionValid(token);
    }

    public boolean isUserAdmin(HttpServletRequest request) {
        String token = this.getRequestToken(request);
        Role role = this.getAuthenticatedUser(token).getRole();
        return role == Role.ADMIN;
    }

    public String getUserAuthenticatedName(HttpServletRequest request) {
        String token = this.getRequestToken(request);
        return this.getAuthenticatedUser(token).getName();
    }

    public Long getAuthenticatedUserId(HttpServletRequest request) {
        String token = this.getRequestToken(request);
        return this.getAuthenticatedUser(token).getId();
    }

    public String authenticateUser(String username, String password) {
        User user = this.getUserFromRepository(username);
        if (user != null && UserPropertiesValidator.validatePassword(password, user.getPassword())) {
            Session session = Session.create(user);
            authenticatedUsers.put(session.getSessionId(), session);
            return session.toString();
        } else {
            return ""; // Authentication failed
        }
    }

    private User getUserFromRepository(String userName) {
        return this.usersRepository.getUserByUsername(userName);
    }

    // Check if a session is valid (user is authenticated and token is still valid)
    public boolean isSessionValid(String sessionId) {
        if (!this.isSessionRegistered(sessionId)) return false;

        if (this.wasUserDeleted(sessionId) || this.hasSessionExpired(sessionId)) {
            this.removeSession(sessionId);
            return false;
        } else {
            this.extendSession(sessionId);
            return true;
        }
    }

    private boolean isSessionRegistered(String sessionId) {
        return authenticatedUsers.containsKey(sessionId);
    }

    private boolean hasSessionExpired(String sessionId) {
        return this.authenticatedUsers.get(sessionId).hasSessionExpired();
    }

    private boolean wasUserDeleted(String sessionId) {
        return this.getUserFromRepository(this.getAuthenticatedUser(sessionId).getName()) == null;
    }

    private void extendSession(String sessionId) {
        this.authenticatedUsers.get(sessionId).extendExpirationTime();
    }

    // Get the authenticated user associated with a session
    public User getAuthenticatedUser(String sessionId) {
        return authenticatedUsers.get(sessionId).getUser();
    }

    // Logout (invalidate) a session
    public boolean removeSession(String sessionId) {
        return authenticatedUsers.remove(sessionId) != null;
    }

    public static synchronized AuthenticatedUsersPoolManager getInstance(UsersRepository usersRepository) {
        if (instance == null) {
            synchronized (AuthenticatedUsersPoolManager.class) {
                if (instance == null) instance = new AuthenticatedUsersPoolManager(usersRepository);
            }
        }
        return instance;
    }
}
